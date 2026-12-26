package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.DeleteSavedBjdUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.ObserveSavedBjdsUseCase
import javax.inject.Inject

/**
 * 저장한 법정동 관리 화면의 ViewModel. (#235)
 *
 * 목록은 DB를 관찰한다. 지우면 DB가 새 목록을 보내서, 지운 뒤 목록을 다시 부르지 않는다.
 *
 * 읽기에 실패하면 Flow가 끝나서, 다시 시도는 관찰을 새로 시작하는 것이다.
 * 시작 요청을 [loadRequests]로 보내고 collectLatest로 받는다. 새 요청이 오면 이전 관찰은
 * 알아서 취소되어 작업(Job)을 직접 들고 있지 않는다. 검색 화면의 검색 채널과 같은 모양이다
 */
@HiltViewModel
internal class SavedBjdListViewModel @Inject constructor(
    private val observeSavedBjds: ObserveSavedBjdsUseCase,
    private val deleteSavedBjd: DeleteSavedBjdUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SavedBjdListUiState())
    val state: StateFlow<SavedBjdListUiState> = _state.asStateFlow()

    private val _effects = Channel<SavedBjdListEffect>(Channel.BUFFERED)
    val effects: Flow<SavedBjdListEffect> = _effects.receiveAsFlow()

    /** 관찰 시작 요청. 처음 한 번과 다시 시도할 때 보낸다 */
    private val loadRequests = Channel<Unit>(Channel.CONFLATED)

    init {
        loadRequests.trySend(Unit)
        viewModelScope.launch {
            loadRequests.receiveAsFlow().collectLatest { observe() }
        }
    }

    fun onIntent(intent: SavedBjdListIntent) {
        when (intent) {
            SavedBjdListIntent.StartEdit ->
                _state.update { it.copy(mode = SavedBjdListUiState.Mode.EDITING) }

            SavedBjdListIntent.FinishEdit ->
                _state.update { it.copy(mode = SavedBjdListUiState.Mode.VIEWING) }
            is SavedBjdListIntent.DeleteClicked -> delete(intent.code)
            SavedBjdListIntent.Retry -> loadRequests.trySend(Unit)
        }
    }

    /** 목록을 관찰한다. 실패하면 FAILED로 두고 끝난다 */
    private suspend fun observe() {
        _state.update { it.copy(status = SavedBjdListUiState.Status.LOADING) }
        observeSavedBjds()
            .map { list -> list.map { SavedBjdItem(code = it.code, name = it.name) } }
            .catch { _state.update { it.copy(status = SavedBjdListUiState.Status.FAILED) } }
            .collect { items ->
                _state.update {
                    // 다 지우면 편집할 게 없으니 보기 모드로 돌아간다
                    val mode: SavedBjdListUiState.Mode =
                        if (items.isEmpty()) SavedBjdListUiState.Mode.VIEWING else it.mode
                    it.copy(
                        items = items,
                        status = SavedBjdListUiState.Status.LOADED,
                        mode = mode,
                    )
                }
            }
    }

    private fun delete(code: String) {
        viewModelScope.launch {
            deleteSavedBjd(code).onFailure { _effects.trySend(SavedBjdListEffect.DeleteFailed) }
        }
    }
}

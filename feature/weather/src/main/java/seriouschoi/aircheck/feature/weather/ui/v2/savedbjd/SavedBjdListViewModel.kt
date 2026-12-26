package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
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
 * 목록은 DB를 관찰한다. 지우면 DB가 새 목록을 보내서, 지운 뒤 목록을 다시 부르지 않는다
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

    private var observeJob: Job? = null

    init {
        observe()
    }

    fun onIntent(intent: SavedBjdListIntent) {
        when (intent) {
            SavedBjdListIntent.StartEdit ->
                _state.update { it.copy(mode = SavedBjdListUiState.Mode.EDITING) }

            SavedBjdListIntent.FinishEdit ->
                _state.update { it.copy(mode = SavedBjdListUiState.Mode.VIEWING) }
            is SavedBjdListIntent.DeleteClicked -> delete(intent.code)
            SavedBjdListIntent.Retry -> observe()
        }
    }

    /** 관찰을 (다시) 시작한다. 읽기에 실패하면 Flow가 끝나므로 다시 시도는 새로 관찰하는 것이다 */
    private fun observe() {
        observeJob?.cancel()
        _state.update { it.copy(status = SavedBjdListUiState.Status.LOADING) }
        observeJob = viewModelScope.launch {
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
    }

    private fun delete(code: String) {
        viewModelScope.launch {
            deleteSavedBjd(code).onFailure { _effects.trySend(SavedBjdListEffect.DeleteFailed) }
        }
    }
}

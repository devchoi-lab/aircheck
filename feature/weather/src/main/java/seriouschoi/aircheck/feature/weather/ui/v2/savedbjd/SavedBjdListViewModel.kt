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
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.usecase.v2.DeleteSavedBjdUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentWeatherUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.ObserveSavedBjdsUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.ReorderSavedBjdsUseCase
import javax.inject.Inject

/**
 * 저장한 법정동 관리 화면의 ViewModel (#235)
 *
 * - 목록은 DB를 관찰한다. 지우거나 순서를 저장하면 DB가 새 목록을 보낸다
 * - 관찰은 init에서 [loadRequests]로만 시작한다. 새 요청이 오면 이전 관찰은 취소된다
 * - 읽기나 순서 저장에 실패하면 관찰을 다시 시작한다
 * - 순서는 드래그 중엔 화면에서만 바꾸고, 놓을 때 한 번 저장한다 (#236)
 * - 현재 날씨는 목록에 새로 들어온 동만, 동마다 따로 받는다 (#243)
 * - 상태가 어떻게 바뀌는지는 SavedBjdListStateMapper에 둔다
 */
@HiltViewModel
internal class SavedBjdListViewModel @Inject constructor(
    private val observeSavedBjds: ObserveSavedBjdsUseCase,
    private val deleteSavedBjd: DeleteSavedBjdUseCase,
    private val reorderSavedBjds: ReorderSavedBjdsUseCase,
    private val getCurrentWeather: GetCurrentWeatherUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(SavedBjdListUiState())
    val state: StateFlow<SavedBjdListUiState> = _state.asStateFlow()

    private val _effects = Channel<SavedBjdListEffect>(Channel.BUFFERED)
    val effects: Flow<SavedBjdListEffect> = _effects.receiveAsFlow()

    /** 관찰 시작 요청. 처음 한 번, 다시 시도할 때, 순서 저장에 실패했을 때 보낸다 */
    private val loadRequests = Channel<Unit>(Channel.CONFLATED)

    init {
        loadRequests.trySend(Unit)
        viewModelScope.launch {
            loadRequests.receiveAsFlow().collectLatest {
                _state.update { it.loading() }
                observeSavedBjds()
                    .catch { _state.update { it.failed() } }
                    .collect { list ->
                        val newOnes: List<SavedBjd> = _state.value.newOnes(list)
                        _state.update { it.withSaved(list) }
                        newOnes.forEach { fetchWeather(it) }
                    }
            }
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

            is SavedBjdListIntent.Move ->
                _state.update { it.moved(fromCode = intent.fromCode, toCode = intent.toCode) }

            SavedBjdListIntent.DragEnded -> saveOrder()
        }
    }

    /**
     * 화면의 순서를 저장한다. 저장하면 DB가 같은 순서의 목록을 보낸다.
     * 실패하면 DB는 그대로라 새 목록이 오지 않는다. 관찰을 다시 시작해 저장된 순서로 되돌린다
     */
    private fun saveOrder() {
        val codes: List<String> = _state.value.items.map { it.code }
        viewModelScope.launch {
            reorderSavedBjds(codes).onFailure {
                _effects.trySend(SavedBjdListEffect.ReorderFailed)
                loadRequests.trySend(Unit)
            }
        }
    }

    private fun fetchWeather(bjd: SavedBjd) {
        viewModelScope.launch {
            val result: Result<CurrentWeather> = getCurrentWeather(lat = bjd.lat, lng = bjd.lng)
            _state.update { it.withWeather(code = bjd.code, result = result) }
        }
    }

    private fun delete(code: String) {
        viewModelScope.launch {
            deleteSavedBjd(code).onFailure { _effects.trySend(SavedBjdListEffect.DeleteFailed) }
        }
    }
}

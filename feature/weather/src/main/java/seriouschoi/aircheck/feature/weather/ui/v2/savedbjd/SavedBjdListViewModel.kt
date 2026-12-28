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
 * 저장한 법정동 관리 화면의 ViewModel. (#235)
 *
 * 목록은 DB를 관찰한다. 지우면 DB가 새 목록을 보내서, 지운 뒤 목록을 다시 부르지 않는다.
 *
 * 읽기에 실패하면 Flow가 끝나서, 다시 시도는 관찰을 새로 시작하는 것이다.
 * 순서 저장에 실패했을 때도 관찰을 새로 시작해, DB가 보내는 목록으로 저장된 순서로 되돌린다.
 * 시작 요청을 [loadRequests]로 보내고 collectLatest로 받는다. 새 요청이 오면 이전 관찰은
 * 알아서 취소되어 작업(Job)을 직접 들고 있지 않는다. 검색 화면의 검색 채널과 같은 모양이다.
 * 관찰은 init의 이 길 하나뿐이다. 따로 부를 함수가 없어서 관찰이 두 개 돌 수 없다.
 *
 * 순서 바꾸기는 드래그 중에는 화면 상태만 바꾸고, 놓을 때 한 번 저장한다 (#236).
 * 칸마다 저장하면 DB가 칸마다 새 목록을 보낸다.
 *
 * 현재 날씨는 목록에 처음 들어온 동만 받는다 (#243). 지우거나 순서를 바꿀 때는 다시 받지 않는다.
 * 동마다 따로 받아서, 한 곳이 늦거나 실패해도 다른 줄은 먼저 보인다.
 *
 * 상태가 어떻게 바뀌는지는 SavedBjdListStateMapper에 둔다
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

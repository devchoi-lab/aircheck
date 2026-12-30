package seriouschoi.aircheck.feature.weather.ui.v2.pager

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.ObserveSavedBjdsUseCase
import javax.inject.Inject

/**
 * 날씨 페이저의 ViewModel (#270)
 *
 * - 저장한 동 목록만 안다. 날씨는 페이지마다 요약 화면의 ViewModel이 따로 받는다
 * - 목록은 DB를 관찰한다. 위치 관리에서 저장·삭제·순서를 바꾸면 페이지가 따라 바뀐다
 * - 관찰은 [loadRequests]로만 시작한다. 처음 한 번, 다시 시도할 때 보낸다
 * - 상태가 어떻게 바뀌는지는 WeatherPagerStateMapper에 둔다
 */
@HiltViewModel
internal class WeatherPagerViewModel @Inject constructor(
    private val observeSavedBjds: ObserveSavedBjdsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherPagerUiState())
    val state: StateFlow<WeatherPagerUiState> = _state.asStateFlow()

    private val loadRequests = Channel<Unit>(Channel.CONFLATED)

    init {
        loadRequests.trySend(Unit)
        viewModelScope.launch {
            loadRequests.receiveAsFlow().collectLatest {
                observeSavedBjds()
                    .catch { _state.update { it.loadFailed() } }
                    .collect { list -> _state.update { it.withSaved(list) } }
            }
        }
    }

    fun onIntent(intent: WeatherPagerIntent) {
        when (intent) {
            WeatherPagerIntent.Retry -> loadRequests.trySend(Unit)
        }
    }
}

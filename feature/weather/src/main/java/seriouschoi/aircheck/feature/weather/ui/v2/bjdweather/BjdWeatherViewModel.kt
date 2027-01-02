package seriouschoi.aircheck.feature.weather.ui.v2.bjdweather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.isFresh
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.startLoading
import seriouschoi.aircheck.feature.weather.ui.v2.summary.withResult
import java.time.Clock
import javax.inject.Inject

/**
 * 법정동 날씨 화면의 ViewModel. 고른 동 한 곳의 날씨만 맡는다 (#208, #310).
 *
 * 보여 줄 동은 [BjdWeatherIntent.Show]로 받는다. 위치가 고정이라 새로고침은 날씨만 다시 받는다.
 *
 * @param clock 받은 지 얼마나 됐는지 잰다 (#306). 테스트에서 시간을 옮기려고 주입받는다
 */
@HiltViewModel
internal class BjdWeatherViewModel @Inject constructor(
    private val getWeatherSummary: GetWeatherSummaryUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(BjdWeatherState())

    /** 화면에는 UI 상태만 내보낸다. 이유는 [BjdWeatherState] 참고 */
    val state: StateFlow<WeatherSummaryUiState> = _state
        .map { it.ui }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value.ui)

    private val intents = Channel<BjdWeatherIntent>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            // 새 Intent가 오면 하던 로딩은 취소된다. 지금은 모든 Intent가 로딩이라 괜찮지만,
            // 로딩을 끊으면 안 되는 Intent가 생기면 흐름을 나눠야 한다
            intents.receiveAsFlow().collectLatest(::handle)
        }
    }

    fun onIntent(intent: BjdWeatherIntent) {
        intents.trySend(intent)
    }

    private suspend fun handle(intent: BjdWeatherIntent) {
        when (intent) {
            is BjdWeatherIntent.Show -> show(intent.location, intent.dongName)
            BjdWeatherIntent.Refresh -> load()
        }
    }

    private suspend fun show(newLocation: LatLng, newName: String) {
        val current = _state.value
        val sameLocation = newLocation == current.location && newName == current.dongName
        // 페이저는 보이는 페이지만 그려서, 페이지에 돌아올 때마다 Show가 다시 온다 (#306).
        // 받은 지 얼마 안 됐으면 그대로 보여 준다
        if (sameLocation && isFresh(current.loadedAt, clock.instant())) return

        // 동이 바뀌면 이전 동의 내용을 비운다. 같은 동이면 새 결과가 올 때까지 남긴다
        if (!sameLocation) {
            _state.value =
                BjdWeatherState(location = newLocation, dongName = newName)
        }
        load()
    }

    /**
     * 날씨를 받는다. Show 전의 Refresh는 무시한다.
     *
     * 받은 시각은 요청을 보낸 때로 남긴다. 응답이 늦게 와도 내용은 요청한 때의 것이다
     */
    private suspend fun load() {
        val location = _state.value.location ?: return
        val requestedAt = clock.instant()
        // 받는 동안은 시각을 지워서, 중간에 끊기면 돌아왔을 때 다시 받는다
        _state.update { it.copy(ui = it.ui.startLoading(it.dongName), loadedAt = null) }
        val result = getWeatherSummary(location.lat, location.lng)
        _state.update {
            val ui = it.ui.withResult(result, locationName = it.dongName)
            it.copy(ui = ui, loadedAt = requestedAt.takeIf { ui.isComplete })
        }
    }
}

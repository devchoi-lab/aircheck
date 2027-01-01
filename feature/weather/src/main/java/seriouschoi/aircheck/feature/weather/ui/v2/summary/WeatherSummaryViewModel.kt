package seriouschoi.aircheck.feature.weather.ui.v2.summary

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
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import java.time.Clock
import javax.inject.Inject

/**
 * 날씨 요약 화면의 ViewModel. 한 위치의 날씨 상태만 맡는다. (#208)
 *
 * 보여 줄 위치는 [WeatherSummaryIntent.Show]로 받는다.
 *
 * @param clock 받은 지 얼마나 됐는지 잰다 (#306). 테스트에서 시간을 옮기려고 주입받는다
 */
@HiltViewModel
internal class WeatherSummaryViewModel @Inject constructor(
    private val getWeatherSummary: GetWeatherSummaryUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherSummaryState())

    /** 화면에는 UI 상태만 내보낸다. 이유는 [WeatherSummaryState] 참고 */
    val state: StateFlow<WeatherSummaryUiState> = _state
        .map { it.ui }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value.ui)

    private val intents = Channel<WeatherSummaryIntent>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            // 새 Intent가 오면 하던 로딩은 취소된다. 지금은 모든 Intent가 로딩이라 괜찮지만,
            // 로딩을 끊으면 안 되는 Intent가 생기면 흐름을 나눠야 한다
            intents.receiveAsFlow().collectLatest(::handle)
        }
    }

    fun onIntent(intent: WeatherSummaryIntent) {
        intents.trySend(intent)
    }

    private suspend fun handle(intent: WeatherSummaryIntent) {
        when (intent) {
            is WeatherSummaryIntent.Show -> show(
                newLocation = Coordinate(intent.lat, intent.lng),
                newName = intent.locationName,
                refreshKey = intent.refreshKey,
            )

            WeatherSummaryIntent.Refresh -> load()
        }
    }

    private suspend fun show(newLocation: Coordinate, newName: String?, refreshKey: Int) {
        val current = _state.value
        val sameLocation = newLocation == current.location && newName == current.locationName
        // 바깥에서 새로고침했다 (#310). 이유는 [WeatherSummaryIntent.Show.refreshKey] 참고
        val refreshed = refreshKey != current.refreshKey
        // 페이저는 보이는 페이지만 그려서, 페이지에 돌아올 때마다 Show가 다시 온다 (#306).
        // 받은 지 얼마 안 됐으면 그대로 보여 준다
        if (sameLocation && !refreshed && current.isFresh(clock.instant())) return

        // 위치가 바뀌면 이전 위치의 내용을 비운다. 같은 위치이거나 새로고침이면 새 결과가 올 때까지 남긴다
        _state.value = if (!sameLocation && !refreshed) {
            WeatherSummaryState(
                location = newLocation,
                locationName = newName,
                refreshKey = refreshKey,
            )
        } else {
            current.copy(location = newLocation, locationName = newName, refreshKey = refreshKey)
        }
        load()
    }

    /** 위치를 받기 전(Show 전)의 Refresh는 무시한다. */
    private suspend fun load() {
        val location = _state.value.location ?: return
        val locationName = _state.value.locationName
        // 받기 시작한 시각으로 잰다. 응답이 늦게 와도 내용은 요청한 때의 것이다
        val requestedAt = clock.instant()
        _state.update { it.copy(ui = it.ui.startLoading(locationName), loadedAt = null) }
        val result = getWeatherSummary(location.latitude, location.longitude)
        _state.update {
            val ui = it.ui.withResult(result, locationName = locationName)
            // 못 받았거나 일부만 받았으면 돌아왔을 때 다시 받게 시각을 남기지 않는다
            val complete = ui.content != null && ui.error == null
            it.copy(ui = ui, loadedAt = if (complete) requestedAt else null)
        }
    }
}

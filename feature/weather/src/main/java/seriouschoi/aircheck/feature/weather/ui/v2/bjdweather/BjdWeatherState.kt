package seriouschoi.aircheck.feature.weather.ui.v2.bjdweather

import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.RELOAD_AFTER
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import java.time.Instant

/**
 * 법정동 날씨 ViewModel이 들고 있는 상태 (#310).
 *
 * 화면에는 [ui]만 내보낸다. 위치·받은 시각은 ViewModel이 다시 받을지 정할 때만 쓴다.
 * 화면이 그리지 않는 값까지 넘기면 그 값이 바뀔 때도 상태가 새로 나가고, 화면이 쓰면 안 되는 값에
 * 손댈 수 있다.
 *
 * @param location 지금 [ui]의 내용이 어느 동의 것인지. [BjdWeatherIntent.Show] 전에는 null
 * @param dongName 맨 위 줄에 쓸 이름
 * @param loadedAt [ui]의 내용을 빠짐없이 받은 요청을 보낸 시각 (#306). 못 받았으면 null
 */
internal data class BjdWeatherState(
    val location: LatLng? = null,
    val dongName: String? = null,
    val ui: WeatherSummaryUiState = WeatherSummaryUiState(),
    val loadedAt: Instant? = null,
)

/** 법정동 날씨 화면에서 일어나는 동작 */
internal sealed interface BjdWeatherIntent {
    /**
     * 이 동의 날씨를 보여 주기. 화면이 보일 때 보낸다.
     * 같은 동을 받은 지 [RELOAD_AFTER]가 안 됐으면 다시 받지 않는다 (#306)
     *
     * @param dongName 맨 위 줄에 쓸 이름
     */
    data class Show(val location: LatLng, val dongName: String) : BjdWeatherIntent

    /** 당겨서 새로고침, 오류 뒤 다시 시도. 받은 지 얼마 안 됐어도 다시 받는다 (#306) */
    data object Refresh : BjdWeatherIntent
}

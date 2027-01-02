package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState

/**
 * 현재 위치 ViewModel이 들고 있는 상태 (#269, #310).
 *
 * 위치 찾기와 날씨 받기를 같이 맡는다. 당기면 위치부터 다시 찾아야 해서, 둘을 나누면 화면이
 * 두 ViewModel을 이어 줘야 한다.
 *
 * @param weather 찾은 위치와 그 날씨. 위치를 한 번도 못 찾았으면 [WeatherSummaryState.location]이 null
 * @param locating 위치를 찾는 중
 * @param locateFailed 마지막으로 위치를 찾다가 실패했다. 다시 찾기 시작하면 지운다
 */
internal data class CurrentLocationState(
    val weather: WeatherSummaryState = WeatherSummaryState(),
    val locating: Boolean = true,
    val locateFailed: Boolean = false,
)

/** 현재 위치 날씨 화면의 상태 */
internal sealed interface CurrentLocationUiState {
    /** 처음 위치를 찾는 중. 다시 시도할 때도 */
    data object Locating : CurrentLocationUiState

    /** 위치를 한 번도 못 찾았다. 위치가 꺼져 있거나 시간 안에 못 찾은 경우 등. 다시 시도할 수 있다 */
    data object Failed : CurrentLocationUiState

    /**
     * 위치를 한 번은 찾았다. 그 위치의 날씨를 그린다.
     *
     * 다시 찾는 동안에도, 다시 찾다 실패해도 이전 날씨를 남긴다 (#310).
     * 같은 곳에서도 GPS 좌표가 흔들려서, 다시 찾을 때마다 화면을 비우면 깜빡인다.
     *
     * @param relocating 당겨서 위치를 다시 찾는 중
     * @param relocateFailed 다시 찾다 실패했다. 배너를 보인다
     */
    data class Located(
        val weather: WeatherSummaryUiState,
        val relocating: Boolean = false,
        val relocateFailed: Boolean = false,
    ) : CurrentLocationUiState
}

/** 화면에서 일어나는 동작 */
internal sealed interface CurrentLocationIntent {
    /** 페이지가 보임. 받은 지 30분이 지났으면 날씨만 다시 받는다 (#306) */
    data object Shown : CurrentLocationIntent

    /** 당겨서 새로고침. 위치부터 다시 찾고, 찾은 곳의 날씨를 받는다 (#310) */
    data object Refresh : CurrentLocationIntent

    /** 위치를 못 찾은 뒤 다시 시도. 위치부터 다시 찾는다 */
    data object Retry : CurrentLocationIntent

    /** 날씨를 못 받은 뒤 다시 시도. 위치는 그대로 두고 날씨만 다시 받는다 */
    data object RetryWeather : CurrentLocationIntent
}

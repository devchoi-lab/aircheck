package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import java.time.Instant

/**
 * 현재 위치 ViewModel이 들고 있는 상태 (#269, #310).
 *
 * 위치 찾기와 날씨 받기를 같이 맡는다. 당기면 위치부터 다시 찾아야 해서, 둘을 나누면 화면이
 * 두 ViewModel을 이어 줘야 한다.
 *
 * 화면에는 [ui]에 위치 상태를 접어 넣어 [WeatherSummaryUiState]로 내보낸다. 위치를 찾는 중은 불러오는 중으로, 못 찾음은 오류로
 * 접어 넣어서 요약 화면 하나로 그린다. 따로 그리면 요약 화면과 같은 모양을 두 번 맞춰야 한다.
 *
 * @param location 마지막으로 찾은 위치. [ui]의 내용이 이 위치의 것이다. 한 번도 못 찾았으면 null
 * @param ui 찾은 위치의 날씨. 위치 상태는 아직 접어 넣기 전이다
 * @param loadedAt [ui]의 내용을 빠짐없이 받은 요청을 보낸 시각 (#306). 못 받았으면 null
 * @param locating 위치를 찾는 중
 * @param locateFailed 마지막으로 위치를 찾다가 실패했다. 다시 찾기 시작하면 지운다.
 *   다시 찾다 실패해도 이전 날씨는 남긴다. 같은 곳에서도 GPS 좌표가 흔들려서, 비우면 깜빡인다
 */
internal data class CurrentLocationState(
    val location: LatLng? = null,
    val ui: WeatherSummaryUiState = WeatherSummaryUiState(),
    val loadedAt: Instant? = null,
    val locating: Boolean = true,
    val locateFailed: Boolean = false,
)

/** 화면에서 일어나는 동작 */
internal sealed interface CurrentLocationIntent {
    /** 페이지가 보임. 받은 지 30분이 지났으면 날씨만 다시 받는다 (#306) */
    data object Shown : CurrentLocationIntent

    /** 당겨서 새로고침. 위치부터 다시 찾고, 찾은 곳의 날씨를 받는다 (#310) */
    data object Refresh : CurrentLocationIntent

    /** 오류 배너의 다시 시도. 위치를 못 찾았으면 위치부터, 아니면 날씨만 다시 받는다 */
    data object Retry : CurrentLocationIntent
}

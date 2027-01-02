package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState

/**
 * ViewModel 상태를 요약 화면의 상태로 바꾼다 (#269, #310).
 *
 * - 위치를 찾는 중은 불러오는 중이다. 날씨가 있으면 동그라미, 없으면 막대가 된다
 * - 위치를 못 찾았으면 날씨 오류보다 먼저 보인다. 위치부터 찾아야 날씨를 다시 받을 수 있다
 * - 이름은 서버가 찾아 주기 전까지 "현재 위치"다
 *
 * 실패 이유(위치 꺼짐, 시간 초과 등)는 나누지 않는다. 지금 화면에서 할 수 있는 일이 다시 시도뿐이다.
 * 이유마다 할 일이 달라지면(위치 설정 열기 등) 그때 나눈다.
 */
internal fun CurrentLocationState.toUiState(): WeatherSummaryUiState {
    val ui = weather.ui
    return ui.copy(
        isLoading = ui.isLoading || locating,
        error = if (locateFailed) WeatherSummaryUiState.Error.LOCATE_FAILED else ui.error,
        locationName = ui.locationName ?: CurrentLocationName,
    )
}

private val CurrentLocationName: UiText =
    UiText.StringResource(R.string.label_current_location_name)

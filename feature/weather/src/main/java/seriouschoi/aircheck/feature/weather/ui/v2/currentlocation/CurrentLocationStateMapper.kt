package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

/**
 * ViewModel 상태를 화면 상태로 바꾼다 (#269, #310).
 *
 * 실패 이유(위치 꺼짐, 시간 초과 등)는 나누지 않는다. 지금 화면에서 할 수 있는 일이 다시 시도뿐이다.
 * 이유마다 할 일이 달라지면(위치 설정 열기 등) 그때 나눈다.
 */
internal fun CurrentLocationState.toUiState(): CurrentLocationUiState = when {
    weather.location == null && locating -> CurrentLocationUiState.Locating

    weather.location == null -> CurrentLocationUiState.Failed

    else -> CurrentLocationUiState.Located(
        weather = weather.ui,
        relocating = locating,
        relocateFailed = locateFailed,
    )
}

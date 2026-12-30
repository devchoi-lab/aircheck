package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

/**
 * 현재 위치 날씨 화면의 상태 (#269).
 *
 * 이 화면은 좌표를 얻기까지만 맡는다. 좌표를 얻은 뒤의 날씨는 요약 화면이 맡는다.
 * 위치를 읽는 일을 요약 화면에 섞지 않으려고 따로 둔다.
 */
internal sealed interface CurrentLocationUiState {
    /** 위치를 찾는 중. 처음 들어왔을 때와 다시 시도할 때 */
    data object Locating : CurrentLocationUiState

    /** 위치를 못 얻었다. 위치가 꺼져 있거나 시간 안에 못 찾은 경우 등. 다시 시도할 수 있다 */
    data object Failed : CurrentLocationUiState

    /** 좌표를 얻었다. 이 좌표로 요약 화면을 그린다 */
    data class Located(val lat: Double, val lng: Double) : CurrentLocationUiState
}

/** 화면에서 일어나는 동작 */
internal sealed interface CurrentLocationIntent {
    /** 실패 후 다시 찾기 */
    data object Retry : CurrentLocationIntent
}

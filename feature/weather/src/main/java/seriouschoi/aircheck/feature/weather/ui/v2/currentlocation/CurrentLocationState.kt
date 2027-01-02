package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng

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

    /**
     * 좌표를 얻었다. 이 좌표로 요약 화면을 그린다.
     *
     * 당겨서 다시 찾는 동안에도 이 상태로 남는다 (#310). 찾는 중 화면으로 바꾸면 이전 날씨가 사라진다.
     *
     * @param relocating 당겨서 위치를 다시 찾는 중
     * @param relocateFailed 당겨서 다시 찾았지만 못 찾았다. 좌표는 이전 것 그대로다
     * @param refreshKey 당겨서 다시 찾기에 성공할 때마다 오른다. 요약 화면이 날씨를 다시 받는 신호다
     */
    data class Located(
        val location: LatLng,
        val relocating: Boolean = false,
        val relocateFailed: Boolean = false,
        val refreshKey: Int = 0,
    ) : CurrentLocationUiState
}

/** 화면에서 일어나는 동작 */
internal sealed interface CurrentLocationIntent {
    /** 실패 후 다시 찾기 */
    data object Retry : CurrentLocationIntent

    /** 좌표를 얻은 뒤 당겨서 새로고침. 위치를 다시 찾고 그 좌표로 날씨를 다시 받는다 (#310) */
    data object Refresh : CurrentLocationIntent
}

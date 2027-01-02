package seriouschoi.aircheck.feature.weather.ui.v2.common

/**
 * 화면이 주고받는 좌표 (#310). 위도와 경도는 따로 있을 수 없는 값이라 묶는다.
 *
 * 도메인의 Coordinate를 쓰지 않는 건 화면 파라미터가 도메인 타입에 묶이지 않게 하려는 것이다.
 */
internal data class LatLng(val lat: Double, val lng: Double)

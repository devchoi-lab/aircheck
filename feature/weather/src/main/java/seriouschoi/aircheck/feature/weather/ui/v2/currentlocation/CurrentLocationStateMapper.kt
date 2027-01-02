package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng

/**
 * 위치 조회 결과를 화면 상태로 바꾼다 (#269).
 *
 * 실패 이유(위치 꺼짐, 시간 초과 등)는 나누지 않는다. 지금 화면에서 할 수 있는 일이 다시 시도뿐이다.
 * 이유마다 할 일이 달라지면(위치 설정 열기 등) 그때 나눈다.
 */
internal fun Result<Coordinate>.toCurrentLocationUiState(): CurrentLocationUiState = fold(
    onSuccess = { CurrentLocationUiState.Located(LatLng(it.latitude, it.longitude)) },
    onFailure = { CurrentLocationUiState.Failed },
)

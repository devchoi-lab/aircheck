package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQualityApiResult

/**
 * 대기질 측정값 조회 (Port)
 *
 * 실패(네트워크 오류, 응답 형식 불일치 등)는 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 */
interface AirMeasurementRepository {
    suspend fun fetch(lat: Double, lng: Double): Result<AirQualityApiResult>
}

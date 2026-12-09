package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeatherApiResult

/**
 * 날씨 예보 조회 (Port). 현재 날씨 + 단기·중기 예보
 *
 * 실패(네트워크 오류, 응답 형식 불일치 등)는 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 */
interface ForecastRepository {
    suspend fun fetch(lat: Double, lng: Double): Result<KmaWeatherApiResult>
}

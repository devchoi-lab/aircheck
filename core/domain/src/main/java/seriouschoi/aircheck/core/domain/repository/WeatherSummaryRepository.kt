package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary

/**
 * 날씨 요약 조회 (Port). 현재·시간별·일별 날씨 + 공기질
 *
 * 실패(네트워크 오류, 응답 형식 불일치 등)는 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 */
interface WeatherSummaryRepository {
    suspend fun fetch(lat: Double, lng: Double): Result<WeatherSummary>
}

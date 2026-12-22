package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.domain.repository.WeatherSummaryRepository
import javax.inject.Inject

/**
 * 한 지역의 날씨 요약 조회 UseCase. (#208)
 *
 * - 서버 호출이나 응답 해석 실패: Result.failure
 * - 서버가 일부 또는 전부를 못 가져옴: Result.success. 못 가져온 것은 [WeatherSummary.errors]에 담긴다.
 *   전부 못 가져와도 서버는 지역 이름과 함께 정상 응답을 준다
 */
class GetWeatherSummaryUseCase @Inject constructor(
    private val repository: WeatherSummaryRepository,
) {
    suspend operator fun invoke(lat: Double, lng: Double): Result<WeatherSummary> =
        repository.fetch(lat, lng)
}

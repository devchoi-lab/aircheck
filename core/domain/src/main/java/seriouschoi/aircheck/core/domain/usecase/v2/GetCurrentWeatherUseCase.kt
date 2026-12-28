package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.repository.CurrentWeatherRepository
import javax.inject.Inject

/**
 * 한 지역의 현재 날씨 조회 UseCase. (#243)
 *
 * 저장한 동 목록처럼 여러 곳을 한꺼번에 보여 줄 때 쓴다. 예보까지 받는 날씨 요약보다 가볍다
 */
class GetCurrentWeatherUseCase @Inject constructor(
    private val repository: CurrentWeatherRepository,
) {
    suspend operator fun invoke(lat: Double, lng: Double): Result<CurrentWeather> =
        repository.fetch(lat, lng)
}

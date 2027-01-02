package seriouschoi.aircheck.feature.weather.ui.v2.common

import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.domain.repository.WeatherSummaryRepository
import seriouschoi.aircheck.feature.weather.ui.v2.summary.testSummary

/** 늘 빠짐없이 받은 요약을 돌려주고, 어느 좌표로 불렸는지 남긴다 */
internal class FakeWeatherSummaryRepository : WeatherSummaryRepository {
    val requests = mutableListOf<LatLng>()

    override suspend fun fetch(lat: Double, lng: Double): Result<WeatherSummary> {
        requests += LatLng(lat, lng)
        return Result.success(testSummary())
    }
}

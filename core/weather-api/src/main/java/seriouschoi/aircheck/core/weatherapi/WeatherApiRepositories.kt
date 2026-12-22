package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.domain.repository.WeatherSummaryRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WeatherSummaryRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
) : WeatherSummaryRepository {
    override suspend fun fetch(lat: Double, lng: Double): Result<WeatherSummary> =
        suspendRunCatching { api.getWeatherSummary(lat, lng).toDomain() }
}

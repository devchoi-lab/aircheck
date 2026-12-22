package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQualityApiResult
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeatherApiResult
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.domain.repository.AirMeasurementRepository
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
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

@Singleton
class ForecastRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
) : ForecastRepository {
    override suspend fun fetch(lat: Double, lng: Double): Result<KmaWeatherApiResult> =
        suspendRunCatching { api.getForecast(lat, lng).toDomain() }
}

@Singleton
class AirMeasurementRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
) : AirMeasurementRepository {
    override suspend fun fetch(lat: Double, lng: Double): Result<AirQualityApiResult> =
        suspendRunCatching { api.getAirQuality(lat, lng).toDomain() }
}

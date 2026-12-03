package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQuality
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeather
import seriouschoi.aircheck.core.domain.repository.AirMeasurementRepository
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForecastRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
) : ForecastRepository {
    override suspend fun fetch(lat: Double, lng: Double): Result<KmaWeather> =
        suspendRunCatching { api.getForecast(lat, lng).toDomain() }
}

@Singleton
class AirMeasurementRepositoryImpl @Inject constructor(
    private val api: WeatherApi,
) : AirMeasurementRepository {
    override suspend fun fetch(lat: Double, lng: Double): Result<AirQuality> =
        suspendRunCatching { api.getAirQuality(lat, lng).toDomain() }
}

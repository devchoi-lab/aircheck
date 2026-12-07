package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeatherInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.HourlyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ParticulateMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherForecast
import java.time.Instant

/*
 * 테스트 전용 데이터. 검증에 영향을 주는 값은 각 테스트에서 인자로 넘긴다.
 */

private val TEST_TIME: Instant = Instant.parse("2026-01-01T00:00:00Z")

internal fun testForecast(errors: List<ForecastError> = emptyList()) = WeatherForecast(
    current = CurrentWeatherInfo(
        temperature = 20.0,
        feelsLike = 19.0,
        precipitation = 0.0,
        humidity = 50,
        windSpeedMs = 1.0,
        windDirection = 90,
        precipitationType = null,
    ),
    hourly = listOf(
        HourlyForecastItem(
            time = TEST_TIME,
            temperature = 20.0,
            feelsLike = 19.0,
            precipitationProbability = 10,
            snowfall = null,
            sky = null,
            precipitationType = null,
        ),
    ),
    daily = emptyList(),
    errors = errors,
)

internal fun testAirQualityInfo(
    no2: GasMeasurement = GasMeasurement(value = 0.01, grade = 1),
) = AirQualityInfo(
    measuredAt = TEST_TIME,
    mainStation = "측정소",
    pm10 = ParticulateMeasurement(value = 30, station = "측정소", grade = 2),
    pm25 = ParticulateMeasurement(value = 15, station = "측정소", grade = 2),
    so2 = GasMeasurement(value = 0.003, grade = 1),
    co = GasMeasurement(value = 0.4, grade = 1),
    o3 = GasMeasurement(value = 0.04, grade = 1),
    no2 = no2,
)

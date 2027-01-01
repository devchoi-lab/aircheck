package seriouschoi.aircheck.feature.weather.ui.v2.summary

import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** 테스트에만 쓰는 날씨 요약. 기본값은 모두 받은 경우다. */
internal val TODAY: LocalDate = LocalDate.of(2026, 12, 22)

internal fun testDaily(date: LocalDate = TODAY, min: Double? = -4.4, max: Double? = 5.6) =
    WeatherSummary.Daily(
        date = date,
        condition = WeatherCondition.SNOW,
        precipitationProbability = 70,
        minTemperature = min,
        maxTemperature = max,
    )

internal fun testSummary(
    today: LocalDate = TODAY,
    current: CurrentWeather? = CurrentWeather(
        observedAt = Instant.parse("2026-12-22T03:00:00Z"),
        condition = WeatherCondition.CLEAR,
        temperature = 3.2,
        feelsLike = null,
    ),
    air: WeatherSummary.Air? = WeatherSummary.Air(
        worst = AirMeasurement(AirPollutant.PM25, 38.0, 3),
        measurements = listOf(AirMeasurement(AirPollutant.PM25, 38.0, 3)),
    ),
    hourly: List<WeatherSummary.Hourly> = listOf(
        WeatherSummary.Hourly(Instant.parse("2026-12-22T03:00:00Z"), null, 3.0, -1.0),
    ),
    daily: List<WeatherSummary.Daily> = listOf(testDaily()),
    errors: List<WeatherSummary.Error> = emptyList(),
) = WeatherSummary(
    locationName = "역삼동",
    timeZone = ZoneId.of("Asia/Seoul"),
    today = today,
    current = current,
    air = air,
    hourly = hourly,
    daily = daily,
    errors = errors,
)

internal val EMPTY_SUMMARY = testSummary(
    current = null,
    air = null,
    hourly = emptyList(),
    daily = emptyList(),
    errors = WeatherSummary.Error.entries,
)

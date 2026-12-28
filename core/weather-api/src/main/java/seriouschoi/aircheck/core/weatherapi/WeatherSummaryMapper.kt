package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.weatherapi.dto.SummaryAirDto
import seriouschoi.aircheck.core.weatherapi.dto.SummaryAirMeasurementDto
import seriouschoi.aircheck.core.weatherapi.dto.SummaryCurrentDto
import seriouschoi.aircheck.core.weatherapi.dto.SummaryDailyDto
import seriouschoi.aircheck.core.weatherapi.dto.SummaryHourlyDto
import seriouschoi.aircheck.core.weatherapi.dto.WeatherSummaryDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/*
 * `/weather/summary` DTO → 도메인 변환.
 * 시각·날짜·enum 문자열을 읽을 수 없으면 예외를 던진다 (기본값으로 채우지 않음).
 * 서버 enum에 없는 이름이 오면 서버·앱 계약이 어긋난 것이므로 실패로 드러낸다.
 */

internal fun WeatherSummaryDto.toDomain() = WeatherSummary(
    locationName = locationName,
    timeZone = ZoneId.of(timeZone),
    today = LocalDate.parse(today),
    current = current?.toDomain(),
    air = airQuality?.toDomain(),
    hourly = hourly.map { it.toDomain() },
    daily = daily.map { it.toDomain() },
    errors = errors.map { WeatherSummary.Error.valueOf(it.target) },
)

private fun SummaryCurrentDto.toDomain() = CurrentWeather(
    observedAt = Instant.parse(observedAt),
    condition = condition?.let { WeatherCondition.valueOf(it) },
    temperature = temperature,
    feelsLike = feelsLike,
)

private fun SummaryAirDto.toDomain() = WeatherSummary.Air(
    worst = worst?.toDomain(),
    measurements = measurements.map { it.toDomain() },
)

private fun SummaryAirMeasurementDto.toDomain() = AirMeasurement(
    pollutant = AirPollutant.valueOf(pollutant),
    value = value,
    grade = grade,
)

private fun SummaryHourlyDto.toDomain() = WeatherSummary.Hourly(
    time = Instant.parse(time),
    condition = condition?.let { WeatherCondition.valueOf(it) },
    temperature = temperature,
    feelsLike = feelsLike,
)

private fun SummaryDailyDto.toDomain() = WeatherSummary.Daily(
    date = LocalDate.parse(date),
    condition = condition?.let { WeatherCondition.valueOf(it) },
    precipitationProbability = precipitationProbability,
    minTemperature = minTemperature,
    maxTemperature = maxTemperature,
)

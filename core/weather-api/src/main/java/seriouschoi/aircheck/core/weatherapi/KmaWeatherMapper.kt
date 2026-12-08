package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.DailyForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.HourlyForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandWeatherType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidTaForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidTaForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.ShortForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.SkyCondition
import seriouschoi.aircheck.core.weatherapi.dto.CurrentWeatherDto
import seriouschoi.aircheck.core.weatherapi.dto.DailyForecastDto
import seriouschoi.aircheck.core.weatherapi.dto.HourlyForecastDto
import seriouschoi.aircheck.core.weatherapi.dto.KmaWeatherDto
import seriouschoi.aircheck.core.weatherapi.dto.MidLandForecastDayDto
import seriouschoi.aircheck.core.weatherapi.dto.MidLandWeatherDto
import seriouschoi.aircheck.core.weatherapi.dto.ShortForecastDto
import java.time.Instant
import java.time.LocalDate

/*
 * `/weather/forecast` DTO → 도메인 변환.
 * 시각·날짜·enum 문자열을 읽을 수 없으면 예외를 던진다 (기본값으로 채우지 않음).
 * 서버 enum에 없는 이름이 오면 서버·앱 계약이 어긋난 것이므로 실패로 드러낸다.
 */

internal fun KmaWeatherDto.toDomain() = KmaWeather(
    shortForecast = shortForecast?.toDomain(),
    midLandForecast = midLandForecast?.let { dto -> MidLandForecast(dto.days.map { it.toDomain() }) },
    midTaForecast = midTaForecast?.let { dto ->
        MidTaForecast(dto.days.map { MidTaForecastDay(LocalDate.parse(it.date), it.minTemp, it.maxTemp) })
    },
)

private fun ShortForecastDto.toDomain() = ShortForecast(
    current = current.toDomain(),
    hourlyForecast = hourlyForecast.map { it.toDomain() },
    dailyForecast = dailyForecast.map { it.toDomain() },
)

private fun CurrentWeatherDto.toDomain() = CurrentWeather(
    temperature = temperature,
    feelsLike = feelsLike,
    precipitation = precipitation,
    humidity = humidity,
    windSpeedMs = windSpeedMs,
    windDirection = windDirection,
    precipitationType = precipitationType?.let { PrecipitationType.valueOf(it) },
)

private fun HourlyForecastDto.toDomain() = HourlyForecast(
    time = Instant.parse(time),
    temperature = temperature,
    feelsLike = feelsLike,
    precipitationProbability = precipitationProbability,
    snowfall = snowfall,
    sky = sky?.let { SkyCondition.valueOf(it) },
    precipitationType = precipitationType?.let { PrecipitationType.valueOf(it) },
)

private fun DailyForecastDto.toDomain() = DailyForecast(
    date = LocalDate.parse(date),
    minTemp = minTemp,
    maxTemp = maxTemp,
    amPrecipProb = amPrecipProb,
    pmPrecipProb = pmPrecipProb,
    amSky = amSky?.let { SkyCondition.valueOf(it) },
    pmSky = pmSky?.let { SkyCondition.valueOf(it) },
    amPrecipitationType = amPrecipitationType?.let { PrecipitationType.valueOf(it) },
    pmPrecipitationType = pmPrecipitationType?.let { PrecipitationType.valueOf(it) },
    isPartial = isPartial,
)

private fun MidLandForecastDayDto.toDomain() = MidLandForecastDay(
    date = LocalDate.parse(date),
    amPrecipProb = amPrecipProb,
    pmPrecipProb = pmPrecipProb,
    amWeather = amWeather?.toDomain(),
    pmWeather = pmWeather?.toDomain(),
)

private fun MidLandWeatherDto.toDomain() = MidLandWeather(
    type = MidLandWeatherType.valueOf(type),
    text = text,
)

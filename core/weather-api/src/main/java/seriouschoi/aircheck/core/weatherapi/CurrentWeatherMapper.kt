package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.weatherapi.dto.CurrentWeatherDto
import java.time.Instant

/*
 * `/weather/current` DTO → 도메인 변환. (#243)
 * 시각·enum 문자열을 읽을 수 없으면 예외를 던진다. 요약 변환과 같은 규칙이다
 */

internal fun CurrentWeatherDto.toDomain() = CurrentWeather(
    observedAt = Instant.parse(observedAt),
    condition = condition?.let { WeatherCondition.valueOf(it) },
    temperature = temperature,
    feelsLike = feelsLike,
)

package seriouschoi.aircheck.core.weatherapi.dto

import kotlinx.serialization.Serializable

/**
 * `/api/v1/weather/forecast` JSON 그대로.
 *
 * 시각·날짜·enum은 문자열로 받고, 도메인 변환은 `KmaWeatherMapper.kt`에서 한다.
 * 서버가 null 필드를 생략해도 같은 뜻이 되도록 nullable 필드는 기본값 null.
 */
@Serializable
data class KmaWeatherDto(
    val shortForecast: ShortForecastDto? = null,
    val midLandForecast: MidLandForecastDto? = null,
    val midTaForecast: MidTaForecastDto? = null,
)

@Serializable
data class ShortForecastDto(
    val current: CurrentWeatherDto,
    val hourlyForecast: List<HourlyForecastDto>,
    val dailyForecast: List<DailyForecastDto>,
)

@Serializable
data class CurrentWeatherDto(
    val temperature: Double? = null,
    val feelsLike: Double? = null,
    val precipitation: Double? = null,
    val humidity: Int? = null,
    val windSpeedMs: Double? = null,
    val windDirection: Int? = null,
    val precipitationType: String? = null,
)

@Serializable
data class HourlyForecastDto(
    /** ISO 8601 UTC. 예: "2026-12-01T03:00:00Z" */
    val time: String,
    val temperature: Double? = null,
    val feelsLike: Double? = null,
    val precipitationProbability: Int? = null,
    val snowfall: Double? = null,
    val sky: String? = null,
    val precipitationType: String? = null,
)

@Serializable
data class DailyForecastDto(
    /** KST 날짜. 예: "2026-12-01" */
    val date: String,
    val minTemp: Double? = null,
    val maxTemp: Double? = null,
    val amPrecipProb: Int? = null,
    val pmPrecipProb: Int? = null,
    val amSky: String? = null,
    val pmSky: String? = null,
    val amPrecipitationType: String? = null,
    val pmPrecipitationType: String? = null,
    /** 하루 전체를 덮지 못한 날인지. 기본값을 두지 않는다 (없으면 온전한 날로 잘못 읽는다) */
    val isPartial: Boolean,
)

@Serializable
data class MidLandForecastDto(
    val days: List<MidLandForecastDayDto>,
)

@Serializable
data class MidLandForecastDayDto(
    val date: String,
    val amPrecipProb: Int? = null,
    val pmPrecipProb: Int? = null,
    val amWeather: MidLandWeatherDto? = null,
    val pmWeather: MidLandWeatherDto? = null,
)

@Serializable
data class MidLandWeatherDto(
    val type: String,
    val text: String,
)

@Serializable
data class MidTaForecastDto(
    val days: List<MidTaForecastDayDto>,
)

@Serializable
data class MidTaForecastDayDto(
    val date: String,
    val minTemp: Int? = null,
    val maxTemp: Int? = null,
)

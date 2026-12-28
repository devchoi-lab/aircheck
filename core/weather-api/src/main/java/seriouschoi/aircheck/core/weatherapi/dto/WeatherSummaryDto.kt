package seriouschoi.aircheck.core.weatherapi.dto

import kotlinx.serialization.Serializable

/**
 * `/api/v1/weather/summary` JSON 그대로.
 *
 * 시각·날짜·enum은 문자열로 받고, 도메인 변환은 `WeatherSummaryMapper.kt`에서 한다.
 * 서버가 null 필드를 생략해도 같은 뜻이 되도록 nullable 필드는 기본값 null.
 */
@Serializable
data class WeatherSummaryDto(
    val locationName: String,
    /** 예보 지역의 시간대. 예: "Asia/Seoul" */
    val timeZone: String,
    /** 예보 지역의 오늘 날짜. 예: "2026-12-21" */
    val today: String,
    val current: SummaryCurrentDto? = null,
    val airQuality: SummaryAirDto? = null,
    val hourly: List<SummaryHourlyDto>,
    val daily: List<SummaryDailyDto>,
    val errors: List<SummaryErrorDto>,
)

@Serializable
data class SummaryCurrentDto(
    /** ISO 8601 UTC. 예: "2026-12-21T03:00:00Z" */
    val observedAt: String,
    val condition: String? = null,
    val temperature: Double? = null,
    val feelsLike: Double? = null,
)

@Serializable
data class SummaryAirDto(
    val worst: SummaryAirMeasurementDto? = null,
    val measurements: List<SummaryAirMeasurementDto>,
)

@Serializable
data class SummaryAirMeasurementDto(
    val pollutant: String,
    val value: Double? = null,
    val grade: Int? = null,
)

@Serializable
data class SummaryHourlyDto(
    /** ISO 8601 UTC. 예: "2026-12-21T03:00:00Z" */
    val time: String,
    val condition: String? = null,
    val temperature: Double? = null,
    val feelsLike: Double? = null,
)

@Serializable
data class SummaryDailyDto(
    /** [WeatherSummaryDto.timeZone] 기준 날짜. 예: "2026-12-21" */
    val date: String,
    val condition: String? = null,
    val precipitationProbability: Int? = null,
    val minTemperature: Double? = null,
    val maxTemperature: Double? = null,
)

@Serializable
data class SummaryErrorDto(
    val target: String,
    val errorCode: String,
    /** 서버 로그에서 원인을 찾는 ID */
    val errorId: String,
)

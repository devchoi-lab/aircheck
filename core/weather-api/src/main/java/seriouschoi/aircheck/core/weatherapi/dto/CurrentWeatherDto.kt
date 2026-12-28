package seriouschoi.aircheck.core.weatherapi.dto

import kotlinx.serialization.Serializable

/**
 * `/api/v1/weather/current` JSON 그대로. (#243)
 *
 * 요약의 현재 날씨와 모양이 같지만 응답마다 따로 둔다. 한쪽만 바뀌어도 다른 쪽이 따라 바뀌지 않게.
 * 서버가 null 필드를 생략해도 같은 뜻이 되도록 nullable 필드는 기본값 null.
 */
@Serializable
data class CurrentWeatherDto(
    /** ISO 8601 UTC. 예: "2026-12-21T03:00:00Z" */
    val observedAt: String,
    val condition: String? = null,
    val temperature: Double? = null,
    val feelsLike: Double? = null,
)

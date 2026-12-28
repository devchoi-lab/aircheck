package seriouschoi.aircheck.core.domain.model.v2.weather

import java.time.Instant

/**
 * 현재 날씨. 값이 없으면 null
 *
 * 날씨 요약의 현재 날씨와 현재 날씨만 주는 API(#243)가 같이 쓴다.
 * 서버도 같은 타입으로 둘을 만들어서, 목록에서 본 날씨와 요약 화면의 현재 날씨가 어긋나지 않는다
 *
 * @param observedAt 관측 시각 (UTC)
 * @param temperature 기온 (℃)
 * @param feelsLike 체감온도 (℃). 바람이 약한 겨울처럼 기상청 계산 조건이 안 맞으면 null
 */
data class CurrentWeather(
    val observedAt: Instant,
    val condition: WeatherCondition?,
    val temperature: Double?,
    val feelsLike: Double?,
)

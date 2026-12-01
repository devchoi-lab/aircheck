package seriouschoi.aircheck.core.domain.model.forecast

import java.time.Instant
import java.time.LocalDate

/**
 * 서버 `/api/v1/weather/forecast` 응답. 서버 모델(KmaWeather) 구조를 그대로 옮긴다.
 *
 * 값이 없는 항목은 기본값으로 채우지 않고 null로 둔다 (서버와 같은 규칙).
 *
 * @param shortForecast   초단기실황 + 단기예보. 조회 실패 시 null
 * @param midLandForecast 중기육상예보 (3~10일). 조회 실패 시 null
 * @param midTaForecast   중기기온예보 (3~10일). 조회 실패 시 null
 */
data class KmaWeather(
    val shortForecast: ShortForecast?,
    val midLandForecast: MidLandForecast?,
    val midTaForecast: MidTaForecast?,
)

/** 초단기실황 + 단기예보 (현재날씨·시간별·일별) */
data class ShortForecast(
    val current: CurrentWeather,
    val hourlyForecast: List<HourlyForecast>,
    val dailyForecast: List<DailyForecast>,
)

/**
 * 현재 날씨 (초단기실황). 초단기실황은 하늘상태(SKY)를 주지 않는다.
 *
 * @param feelsLike 서버 계산 체감온도. 산출 조건 밖이면 null
 * @param windDirection 풍향 (deg, 0~360)
 */
data class CurrentWeather(
    val temperature: Double?,
    val feelsLike: Double?,
    val precipitation: Double?,
    val humidity: Int?,
    val windSpeedMs: Double?,
    val windDirection: Int?,
    val precipitationType: PrecipitationType?,
)

/**
 * 시간별 예보 (단기예보).
 *
 * @param time 예보 시각 (UTC). 표시용 변환(N시, 오늘/내일)은 화면에서 한다
 */
data class HourlyForecast(
    val time: Instant,
    val temperature: Double?,
    val feelsLike: Double?,
    val precipitationProbability: Int?,
    val snowfall: Double?,
    val sky: SkyCondition?,
    val precipitationType: PrecipitationType?,
)

/**
 * 일별 예보 (단기예보 3일). 날짜와 오전/오후 구분은 KST 기준.
 */
data class DailyForecast(
    val date: LocalDate,
    val minTemp: Double?,
    val maxTemp: Double?,
    val amPrecipProb: Int?,
    val pmPrecipProb: Int?,
    val amSky: SkyCondition?,
    val pmSky: SkyCondition?,
    val amPrecipitationType: PrecipitationType?,
    val pmPrecipitationType: PrecipitationType?,
)

/** 중기육상예보 (3~10일) */
data class MidLandForecast(
    val days: List<MidLandForecastDay>,
)

/** @param date 예보 날짜 (KST). 8~10일은 강수확률 단일값을 am/pm 공통으로 쓴다 */
data class MidLandForecastDay(
    val date: LocalDate,
    val amPrecipProb: Int?,
    val pmPrecipProb: Int?,
    val amWeather: MidLandWeather?,
    val pmWeather: MidLandWeather?,
)

/**
 * 중기육상예보 날씨. 기상청 문구 하나에 하늘상태와 강수가 함께 들어 있다.
 *
 * @param text 기상청 원문 ("흐리고 비" 등)
 */
data class MidLandWeather(
    val type: MidLandWeatherType,
    val text: String,
)

/** 중기기온예보 (3~10일) */
data class MidTaForecast(
    val days: List<MidTaForecastDay>,
)

data class MidTaForecastDay(
    val date: LocalDate,
    val minTemp: Int?,
    val maxTemp: Int?,
)

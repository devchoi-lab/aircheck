package seriouschoi.aircheck.core.domain.model.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandWeatherType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.SkyCondition
import java.time.LocalDate

/**
 * 홈 화면의 일별 예보 한 줄. 출처(단기예보/중기예보)에 따라 날씨 표현이 달라 하위 타입으로 나눈다.
 * 기상청 값은 변환하지 않고 그대로 담는다.
 */
sealed interface DailyForecastItem {
    /** 예보 날짜 (KST) */
    val date: LocalDate

    /** 오전 강수 확률 (%) */
    val amPrecipProb: Int?

    /** 오후 강수 확률 (%) */
    val pmPrecipProb: Int?
}

/** 단기예보에서 온 일별 예보. 하루를 다 덮지 못한 날은 최저/최고기온이 중기기온예보 값일 수 있다. */
data class ShortDailyForecastItem(
    override val date: LocalDate,
    /** 최저기온 (℃) */
    val minTemp: Double?,
    /** 최고기온 (℃) */
    val maxTemp: Double?,
    override val amPrecipProb: Int?,
    override val pmPrecipProb: Int?,
    /** 오전 하늘상태 */
    val amSky: SkyCondition?,
    /** 오후 하늘상태 */
    val pmSky: SkyCondition?,
    /** 오전 강수타입 */
    val amPrecipitationType: PrecipitationType?,
    /** 오후 강수타입 */
    val pmPrecipitationType: PrecipitationType?,
) : DailyForecastItem

/** 중기예보(육상 + 기온)에서 온 일별 예보. 8~10일은 강수확률이 오전·오후 같은 값이다. */
data class MidDailyForecastItem(
    override val date: LocalDate,
    /** 최저기온 (℃, 중기기온예보) */
    val minTemp: Int?,
    /** 최고기온 (℃, 중기기온예보) */
    val maxTemp: Int?,
    override val amPrecipProb: Int?,
    override val pmPrecipProb: Int?,
    /** 오전 날씨 (중기육상예보) */
    val amWeather: MidLandWeatherType?,
    /** 오후 날씨 (중기육상예보) */
    val pmWeather: MidLandWeatherType?,
) : DailyForecastItem

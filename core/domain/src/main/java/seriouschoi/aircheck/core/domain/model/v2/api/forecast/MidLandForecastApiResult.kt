package seriouschoi.aircheck.core.domain.model.v2.api.forecast

import java.time.LocalDate

/** 중기육상예보 (3~10일) */
data class MidLandForecastApiResult(
    /** 날짜별 예보 */
    val days: List<Day>,
) {
    /** 중기육상예보 하루치. 8~10일은 강수확률 단일값을 am/pm 공통으로 쓴다. */
    data class Day(
        /** 예보 날짜 (KST) */
        val date: LocalDate,
        /** 오전 강수 확률 (%) */
        val amPrecipProb: Int?,
        /** 오후 강수 확률 (%) */
        val pmPrecipProb: Int?,
        /** 오전 날씨 */
        val amWeather: Weather?,
        /** 오후 날씨 */
        val pmWeather: Weather?,
    )

    /** 중기육상예보 날씨. 기상청 문구 하나에 하늘상태와 강수가 함께 들어 있다. */
    data class Weather(
        /** 서버가 문구를 해석한 분류 */
        val type: MidLandWeatherType,
        /** 기상청 원문 ("흐리고 비" 등) */
        val text: String,
    )
}

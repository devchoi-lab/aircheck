package seriouschoi.aircheck.core.domain.model.v2.api.forecast

import java.time.LocalDate

/** 중기기온예보 (3~10일) */
data class MidTaForecastApiResult(
    /** 날짜별 예보 */
    val days: List<Day>,
) {
    /** 중기기온예보 하루치 */
    data class Day(
        /** 예보 날짜 (KST) */
        val date: LocalDate,
        /** 최저기온 (℃) */
        val minTemp: Int?,
        /** 최고기온 (℃) */
        val maxTemp: Int?,
    )
}

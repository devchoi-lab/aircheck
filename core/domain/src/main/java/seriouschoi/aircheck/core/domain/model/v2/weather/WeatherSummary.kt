package seriouschoi.aircheck.core.domain.model.v2.weather

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * 한 지역의 날씨 요약. 날씨 화면 하나에 필요한 값을 모두 담는다. (#208)
 *
 * 단기·중기예보 합치기, 하루 대표 날씨 고르기는 서버가 끝낸 값이라 앱에서 다시 계산하지 않는다.
 *
 * 일부를 못 가져와도 나머지는 채운다. 못 가져온 것은 비우고 [errors]에 담는다.
 *
 * @param locationName 법정동 이름
 * @param timeZone 예보 지역의 시간대. 시각 표시는 이 시간대로 한다 (#190)
 * @param today 예보 지역의 오늘 날짜. 기기 시계 대신 이 값으로 오늘 예보를 찾는다 (#190)
 * @param current 현재 날씨. 못 가져오면 null
 * @param air 공기질. 못 가져오면 null
 * @param hourly 현재 정시부터 최대 48시간, 시간순. 못 가져오면 비어 있다
 * @param daily [today]부터 날짜순. 못 가져오면 비어 있다
 * @param errors 못 가져온 정보. 모두 가져왔으면 비어 있다
 */
data class WeatherSummary(
    val locationName: String,
    val timeZone: ZoneId,
    val today: LocalDate,
    val current: CurrentWeather?,
    val air: Air?,
    val hourly: List<Hourly>,
    val daily: List<Daily>,
    val errors: List<Error>,
) {
    /**
     * 한 시간의 예보. 값이 없으면 null
     *
     * @param time 예보 시각 (UTC, 정시). 표시용 변환은 화면에서 한다
     * @param temperature 기온 (℃)
     * @param feelsLike 체감온도 (℃)
     */
    data class Hourly(
        val time: Instant,
        val condition: WeatherCondition?,
        val temperature: Double?,
        val feelsLike: Double?,
    )

    /**
     * 하루의 예보. 값이 없으면 null
     *
     * @param date 날짜 ([timeZone] 기준)
     * @param condition 그날 날씨 중 사용자에게 영향이 가장 큰 날씨
     * @param precipitationProbability 그날 가장 높은 강수확률 (%)
     * @param minTemperature 최저기온 (℃)
     * @param maxTemperature 최고기온 (℃)
     */
    data class Daily(
        val date: LocalDate,
        val condition: WeatherCondition?,
        val precipitationProbability: Int?,
        val minTemperature: Double?,
        val maxTemperature: Double?,
    )

    /**
     * 공기질.
     *
     * @param worst 등급이 가장 나쁜 물질. 등급이 하나도 없으면 null
     * @param measurements 물질별 농도와 등급. 값이 없는 물질도 들어 있다
     */
    data class Air(
        val worst: AirMeasurement?,
        val measurements: List<AirMeasurement>,
    )

    /** 날씨 요약에서 못 가져온 정보 */
    enum class Error {
        /** 초단기실황 (현재 날씨) */
        ULTRA_SRT_NCST,

        /** 단기예보 (시간별, 가까운 날짜의 일별) */
        VILAGE_FCST,

        /** 오늘 00시부터의 단기예보 (오늘 최저·최고기온) */
        VILAGE_FCST_OF_DAY,

        /** 중기육상예보 (먼 날짜의 날씨, 강수확률) */
        MID_LAND_FORECAST,

        /** 중기기온예보 (먼 날짜의 최저·최고기온) */
        MID_TA_FORECAST,

        /** 공기질 */
        AIR_QUALITY,
    }
}

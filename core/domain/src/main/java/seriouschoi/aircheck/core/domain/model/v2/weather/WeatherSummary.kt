package seriouschoi.aircheck.core.domain.model.v2.weather

import java.time.Instant
import java.time.LocalDate

/**
 * 한 지역의 날씨 요약. 날씨 화면 하나에 필요한 값을 모두 담는다. (#208)
 *
 * 단기·중기예보 합치기, 하루 대표 날씨 고르기는 서버가 끝낸 값이라 앱에서 다시 계산하지 않는다.
 *
 * 일부를 못 가져와도 나머지는 채운다. 못 가져온 것은 비우고 [errors]에 담는다.
 *
 * @param locationName 법정동 이름
 * @param current 현재 날씨. 못 가져오면 null
 * @param air 공기질. 못 가져오면 null
 * @param hourly 현재 정시부터 최대 48시간, 시간순. 못 가져오면 비어 있다
 * @param daily 오늘부터 날짜순. 못 가져오면 비어 있다
 * @param errors 못 가져온 정보. 모두 가져왔으면 비어 있다
 */
data class WeatherSummary(
    val locationName: String,
    val current: Current?,
    val air: Air?,
    val hourly: List<Hourly>,
    val daily: List<Daily>,
    val errors: List<WeatherSummaryError>,
) {
    /**
     * 현재 날씨. 값이 없으면 null
     *
     * @param observedAt 관측 시각 (UTC)
     * @param temperature 기온 (℃)
     * @param feelsLike 체감온도 (℃). 바람이 약한 겨울처럼 기상청 계산 조건이 안 맞으면 null
     */
    data class Current(
        val observedAt: Instant,
        val condition: WeatherCondition?,
        val temperature: Double?,
        val feelsLike: Double?,
    )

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
     * @param date 날짜 (KST)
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
}

/**
 * 물질 하나의 농도와 등급. 값이 없으면 null
 *
 * @param value 농도. 단위는 [AirPollutant] 참고
 * @param grade 에어코리아 1시간 등급 (1~4, 클수록 나쁨)
 */
data class AirMeasurement(
    val pollutant: AirPollutant,
    val value: Double?,
    val grade: Int?,
)

/** 대기오염 물질. 농도 단위는 PM25·PM10이 μg/m³, 나머지는 ppm */
enum class AirPollutant { PM25, PM10, O3, NO2, SO2, CO }

/** 날씨 상태. 비나 눈이 오면 하늘상태(흐림, 구름많음)는 구분하지 않는다. */
enum class WeatherCondition {
    CLEAR,
    MOSTLY_CLOUDY,
    OVERCAST,
    SHOWER,
    RAIN,
    SNOW,
    RAIN_SNOW,

    /** 기상청 문서에 없는 값이라 서버가 판단하지 못한 날씨 */
    UNKNOWN,
}

/** 날씨 요약에서 못 가져온 정보 */
enum class WeatherSummaryError {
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

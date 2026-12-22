package seriouschoi.aircheck.core.domain.model.v2.weather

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

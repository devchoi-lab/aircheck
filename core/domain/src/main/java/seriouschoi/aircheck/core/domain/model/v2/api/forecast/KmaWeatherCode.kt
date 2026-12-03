package seriouschoi.aircheck.core.domain.model.v2.api.forecast

/**
 * 기상청 코드값. 서버 enum 이름을 그대로 쓴다.
 *
 * UNKNOWN: 값은 왔지만 기상청 문서에 없는 코드 (기상청이 값을 추가했을 때). 값이 없는 것(null)과 구분된다.
 */

/** 강수형태 (PTY). 초단기실황은 전부, 단기예보는 NONE~SHOWER만 내려온다. */
enum class PrecipitationType {
    NONE,
    RAIN,
    RAIN_SNOW,
    SNOW,
    SHOWER,
    RAINDROP,
    RAINDROP_SNOW_FLURRY,
    SNOW_FLURRY,
    UNKNOWN,
}

/** 하늘상태 (SKY). 단기예보에서만 내려온다. */
enum class SkyCondition {
    CLEAR,
    MOSTLY_CLOUDY,
    OVERCAST,
    UNKNOWN,
}

/** 중기육상예보 날씨 문구 */
enum class MidLandWeatherType {
    CLEAR,
    MOSTLY_CLOUDY,
    MOSTLY_CLOUDY_RAIN,
    MOSTLY_CLOUDY_SNOW,
    MOSTLY_CLOUDY_RAIN_SNOW,
    MOSTLY_CLOUDY_SHOWER,
    OVERCAST,
    OVERCAST_RAIN,
    OVERCAST_SNOW,
    OVERCAST_RAIN_SNOW,
    OVERCAST_SHOWER,
    UNKNOWN,
}

package seriouschoi.aircheck.core.domain.model.v2.api.forecast

/**
 * 서버 `/api/v1/weather/forecast` 응답. 서버 모델(KmaWeather) 구조를 그대로 옮긴다.
 *
 * 값이 없는 항목은 기본값으로 채우지 않고 null로 둔다 (서버와 같은 규칙).
 */
data class KmaWeatherApiResult(
    /** 초단기실황 + 단기예보. 조회 실패 시 null */
    val shortForecast: ShortForecastApiResult?,
    /** 중기육상예보 (3~10일). 조회 실패 시 null */
    val midLandForecast: MidLandForecastApiResult?,
    /** 중기기온예보 (3~10일). 조회 실패 시 null */
    val midTaForecast: MidTaForecastApiResult?,
)

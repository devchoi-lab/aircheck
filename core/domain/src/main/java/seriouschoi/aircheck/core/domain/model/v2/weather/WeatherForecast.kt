package seriouschoi.aircheck.core.domain.model.v2.weather

/**
 * 한 지역의 날씨 예보 결과 (현재 날씨 + 시간별 + 일별).
 *
 * 일부 정보만 못 가져온 경우(중기예보 등)에도 성공으로 돌려주고, 못 가져온 것은 [errors]에 담는다.
 * 값이 없을 때 "-"로 보여 줄지, 3일치만 보여 줄지는 받는 쪽(ViewModel)이 정한다.
 */
data class WeatherForecast(
    /** 현재 날씨 */
    val current: CurrentWeatherInfo,
    /** 시간별 예보 */
    val hourly: List<HourlyForecastItem>,
    /** 일별 예보 (날짜순). 단기를 우선하고, 단기에 없는 날짜는 중기를 쓴다. 중기를 못 가져오면 단기가 주는 날짜까지만 있다 */
    val daily: List<DailyForecastItem>,
    /** 가져오지 못한 부분. 비어 있으면 모두 가져온 것 */
    val errors: List<ForecastError>,
)

/** 예보에서 가져오지 못한 부분 */
enum class ForecastError {
    /** 중기육상예보(날씨, 강수확률)를 못 가져옴 */
    MID_LAND_UNAVAILABLE,

    /** 중기기온예보(최저, 최고 기온)를 못 가져옴 */
    MID_TA_UNAVAILABLE,
}

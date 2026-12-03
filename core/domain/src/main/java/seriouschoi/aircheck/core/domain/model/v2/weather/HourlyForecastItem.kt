package seriouschoi.aircheck.core.domain.model.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.SkyCondition
import java.time.Instant

/** 홈 화면의 시간대별 예보 한 칸 (단기예보) */
data class HourlyForecastItem(
    /** 예보 시각 (UTC). 표시용 변환은 화면에서 한다 */
    val time: Instant,
    /** 기온 (℃) */
    val temperature: Double?,
    /** 체감온도 (℃) */
    val feelsLike: Double?,
    /** 강수 확률 (%) */
    val precipitationProbability: Int?,
    /** 적설량 */
    val snowfall: Double?,
    /** 하늘상태 */
    val sky: SkyCondition?,
    /** 강수타입 */
    val precipitationType: PrecipitationType?,
)

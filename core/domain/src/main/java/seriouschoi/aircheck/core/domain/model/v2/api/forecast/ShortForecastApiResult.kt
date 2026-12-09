package seriouschoi.aircheck.core.domain.model.v2.api.forecast

import java.time.Instant
import java.time.LocalDate

/** 초단기실황 + 단기예보 (현재날씨·시간별·일별) */
data class ShortForecastApiResult(
    /** 현재 날씨 (초단기실황) */
    val current: Current,
    /** 시간별 예보 (단기예보) */
    val hourlyForecast: List<Hourly>,
    /** 일별 예보 (단기예보 3일) */
    val dailyForecast: List<Daily>,
) {
    /** 현재 날씨 (초단기실황). 초단기실황은 하늘상태(SKY)를 주지 않는다. */
    data class Current(
        /** 기온 (℃) */
        val temperature: Double?,
        /** 서버 계산 체감온도 (℃). 산출 조건 밖이면 null */
        val feelsLike: Double?,
        /** 1시간 강수량 (mm). 비가 없으면 0.0 */
        val precipitation: Double?,
        /** 습도 (%) */
        val humidity: Int?,
        /** 풍속 (m/s) */
        val windSpeedMs: Double?,
        /** 풍향 (deg, 0~360) */
        val windDirection: Int?,
        /** 강수타입 (기상청 PTY). 초단기실황은 전체 값이 내려온다 */
        val precipitationType: PrecipitationType?,
    )

    /** 시간별 예보 (단기예보) */
    data class Hourly(
        /** 예보 시각 (UTC). 표시용 변환(N시, 오늘/내일)은 화면에서 한다 */
        val time: Instant,
        /** 기온 (℃) */
        val temperature: Double?,
        /** 서버 계산 체감온도 (℃). 산출 조건 밖이면 null */
        val feelsLike: Double?,
        /** 강수 확률 (%) */
        val precipitationProbability: Int?,
        /** 적설량. 기상청 SNO가 범주 문자열이라 숫자로 읽을 수 없으면 null */
        val snowfall: Double?,
        /** 하늘상태 (맑음, 구름많음, 흐림) */
        val sky: SkyCondition?,
        /** 강수타입 (비, 눈 등). 단기예보는 NONE~SHOWER만 내려온다 */
        val precipitationType: PrecipitationType?,
    )

    /** 일별 예보 (단기예보). 날짜와 오전/오후 구분은 KST 기준. 중기예보와 날짜가 겹칠 수 있다. */
    data class Daily(
        /** 예보 날짜 (KST) */
        val date: LocalDate,
        /** 최저기온 (℃) */
        val minTemp: Double?,
        /** 최고기온 (℃) */
        val maxTemp: Double?,
        /** 오전(12시 이전) 강수 확률 최댓값 (%) */
        val amPrecipProb: Int?,
        /** 오후(12시 이후) 강수 확률 최댓값 (%) */
        val pmPrecipProb: Int?,
        /** 오전 하늘상태 */
        val amSky: SkyCondition?,
        /** 오후 하늘상태 */
        val pmSky: SkyCondition?,
        /** 오전 강수타입 */
        val amPrecipitationType: PrecipitationType?,
        /** 오후 강수타입 */
        val pmPrecipitationType: PrecipitationType?,
        /** 하루 전체를 덮지 못한 날. 최저/최고기온 등이 일부 시간만 반영한 값일 수 있다 */
        val isPartial: Boolean,
    )
}

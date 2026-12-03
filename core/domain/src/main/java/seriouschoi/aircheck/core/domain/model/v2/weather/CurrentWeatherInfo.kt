package seriouschoi.aircheck.core.domain.model.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType

/** 홈 화면의 현재 날씨 (초단기실황). 값이 없으면 null */
data class CurrentWeatherInfo(
    /** 기온 (℃) */
    val temperature: Double?,
    /** 체감온도 (℃) */
    val feelsLike: Double?,
    /** 1시간 강수량 (mm) */
    val precipitation: Double?,
    /** 습도 (%) */
    val humidity: Int?,
    /** 풍속 (m/s) */
    val windSpeedMs: Double?,
    /** 풍향 (deg, 0~360) */
    val windDirection: Int?,
    /** 강수타입 (기상청 PTY) */
    val precipitationType: PrecipitationType?,
)

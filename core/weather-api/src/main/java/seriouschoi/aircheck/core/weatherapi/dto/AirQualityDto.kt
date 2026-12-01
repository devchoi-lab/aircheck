package seriouschoi.aircheck.core.weatherapi.dto

import kotlinx.serialization.Serializable

/**
 * `/api/v1/weather/air` JSON 그대로.
 *
 * 측정기기 플래그(`*Flag`)는 서버 enum 이름 문자열. 서버 기본값이 NORMAL이라 항상 내려온다.
 */
@Serializable
data class AirQualityDto(
    val stationName: String,
    val sidoName: String,
    /** ISO 8601 UTC */
    val dataTime: String,
    val pm10: Int? = null,
    val pm10Station: String,
    val pm10GradeAirKorea: Int? = null,
    val pm10Flag: String,
    val pm25: Int? = null,
    val pm25Station: String,
    val pm25GradeAirKorea: Int? = null,
    val pm25Flag: String,
    val khaiValue: Int? = null,
    val khaiGrade: Int? = null,
    val so2: Double? = null,
    val so2GradeAirKorea: Int? = null,
    val so2Flag: String,
    val co: Double? = null,
    val coGradeAirKorea: Int? = null,
    val coFlag: String,
    val o3: Double? = null,
    val o3GradeAirKorea: Int? = null,
    val o3Flag: String,
    val no2: Double? = null,
    val no2GradeAirKorea: Int? = null,
    val no2Flag: String,
)

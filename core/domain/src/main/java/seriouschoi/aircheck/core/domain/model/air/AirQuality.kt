package seriouschoi.aircheck.core.domain.model.air

import java.time.Instant

/**
 * 서버 `/api/v1/weather/air` 응답. 서버 모델(AirQuality) 구조를 그대로 옮긴다.
 *
 * - `*GradeAirKorea`: 에어코리아 1시간 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨). WHO 등급은 앱에서 계산한다
 * - pm10/pm25 값이 메인 측정소에 없으면 서버가 주변 측정소 값을 쓰고, `pm10Station`/`pm25Station`에 그 측정소를 담는다
 * - 가스류 단위는 ppm, 미세먼지는 μg/m³
 *
 * @param dataTime 측정 시각 (UTC)
 */
data class AirQuality(
    val stationName: String,
    val sidoName: String,
    val dataTime: Instant,
    val pm10: Int?,
    val pm10Station: String,
    val pm10GradeAirKorea: Int?,
    val pm10Flag: MeasurementFlag,
    val pm25: Int?,
    val pm25Station: String,
    val pm25GradeAirKorea: Int?,
    val pm25Flag: MeasurementFlag,
    val khaiValue: Int?,
    val khaiGrade: Int?,
    val so2: Double?,
    val so2GradeAirKorea: Int?,
    val so2Flag: MeasurementFlag,
    val co: Double?,
    val coGradeAirKorea: Int?,
    val coFlag: MeasurementFlag,
    val o3: Double?,
    val o3GradeAirKorea: Int?,
    val o3Flag: MeasurementFlag,
    val no2: Double?,
    val no2GradeAirKorea: Int?,
    val no2Flag: MeasurementFlag,
)

/** 측정기기 상태. NORMAL이 아니면 해당 시간대 측정값을 믿을 수 없다. */
enum class MeasurementFlag {
    NORMAL,
    INSPECTION_AND_CALIBRATION,
    EQUIPMENT_CHECK,
    DATA_ABNORMAL,
    COMMUNICATION_FAILURE,
}

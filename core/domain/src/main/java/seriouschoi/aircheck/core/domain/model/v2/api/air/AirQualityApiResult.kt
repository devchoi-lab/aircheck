package seriouschoi.aircheck.core.domain.model.v2.api.air

import java.time.Instant

/**
 * 서버 `/api/v1/weather/air` 응답. 서버 모델(AirQuality) 구조를 그대로 옮긴다.
 *
 * - `*GradeAirKorea`: 에어코리아 1시간 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨). WHO 등급은 앱에서 계산한다
 * - pm10/pm25 값이 메인 측정소에 없으면 서버가 주변 측정소 값을 쓰고, `pm10Station`/`pm25Station`에 그 측정소를 담는다
 * - 가스류 단위는 ppm, 미세먼지는 μg/m³
 */
data class AirQualityApiResult(
    /** 메인 측정소 이름 */
    val stationName: String,
    /** 시도명 */
    val sidoName: String,
    /** 측정 시각 (UTC) */
    val dataTime: Instant,
    /** 미세먼지(PM10) 농도 (μg/m³) */
    val pm10: Int?,
    /** PM10을 측정한 측정소. 메인 측정소에 값이 없으면 주변 측정소 */
    val pm10Station: String,
    /** PM10 에어코리아 1시간 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val pm10GradeAirKorea: Int?,
    /** PM10 측정기기 상태 */
    val pm10Flag: MeasurementFlag,
    /** 초미세먼지(PM2.5) 농도 (μg/m³) */
    val pm25: Int?,
    /** PM2.5를 측정한 측정소. 메인 측정소에 값이 없으면 주변 측정소 */
    val pm25Station: String,
    /** PM2.5 에어코리아 1시간 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val pm25GradeAirKorea: Int?,
    /** PM2.5 측정기기 상태 */
    val pm25Flag: MeasurementFlag,
    /** 통합대기환경지수(CAI) 값 */
    val khaiValue: Int?,
    /** 통합대기환경지수 등급 (1~4) */
    val khaiGrade: Int?,
    /** 아황산가스(SO2) 농도 (ppm) */
    val so2: Double?,
    /** SO2 에어코리아 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val so2GradeAirKorea: Int?,
    /** SO2 측정기기 상태 */
    val so2Flag: MeasurementFlag,
    /** 일산화탄소(CO) 농도 (ppm) */
    val co: Double?,
    /** CO 에어코리아 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val coGradeAirKorea: Int?,
    /** CO 측정기기 상태 */
    val coFlag: MeasurementFlag,
    /** 오존(O3) 농도 (ppm) */
    val o3: Double?,
    /** O3 에어코리아 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val o3GradeAirKorea: Int?,
    /** O3 측정기기 상태 */
    val o3Flag: MeasurementFlag,
    /** 이산화질소(NO2) 농도 (ppm) */
    val no2: Double?,
    /** NO2 에어코리아 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
    val no2GradeAirKorea: Int?,
    /** NO2 측정기기 상태 */
    val no2Flag: MeasurementFlag,
)

/** 측정기기 상태. NORMAL이 아니면 해당 시간대 측정값을 믿을 수 없다. */
enum class MeasurementFlag {
    /** 정상 (에어코리아 응답에 플래그가 없는 경우도 포함) */
    NORMAL,
    /** 점검 및 교정 */
    INSPECTION_AND_CALIBRATION,
    /** 장비 점검 */
    EQUIPMENT_CHECK,
    /** 자료 이상 */
    DATA_ABNORMAL,
    /** 통신 장애 */
    COMMUNICATION_FAILURE,
}

package seriouschoi.aircheck.core.domain.model.v2.weather

import java.time.Instant

/** 홈 화면의 공기질. 등급은 에어코리아 1시간 등급 (1:좋음/2:보통/3:나쁨/4:매우나쁨) */
data class AirQualityInfo(
    /** 측정 시각 (UTC) */
    val measuredAt: Instant,
    /** 메인 측정소 이름 */
    val mainStation: String,
    /** 미세먼지(PM10) */
    val pm10: ParticulateMeasurement,
    /** 초미세먼지(PM2.5) */
    val pm25: ParticulateMeasurement,
    /** 아황산가스(SO2) */
    val so2: GasMeasurement,
    /** 일산화탄소(CO) */
    val co: GasMeasurement,
    /** 오존(O3) */
    val o3: GasMeasurement,
    /** 이산화질소(NO2) */
    val no2: GasMeasurement,
)

/** 미세먼지 측정값. 측정소는 메인 측정소에 값이 없으면 주변 측정소일 수 있다. */
data class ParticulateMeasurement(
    /** 농도 (μg/m³) */
    val value: Int?,
    /** 측정소 이름 */
    val station: String,
    /** 에어코리아 1시간 등급 */
    val grade: Int?,
)

/** 가스류 측정값 */
data class GasMeasurement(
    /** 농도 (ppm) */
    val value: Double?,
    /** 에어코리아 1시간 등급 */
    val grade: Int?,
)

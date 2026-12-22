package seriouschoi.aircheck.core.domain.model.v2.weather

/** 대기오염 물질. 농도 단위는 PM25·PM10이 μg/m³, 나머지는 ppm */
enum class AirPollutant { PM25, PM10, O3, NO2, SO2, CO }

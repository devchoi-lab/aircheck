package seriouschoi.aircheck.core.weatherapi

import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQualityApiResult
import seriouschoi.aircheck.core.domain.model.v2.api.air.MeasurementFlag
import seriouschoi.aircheck.core.weatherapi.dto.AirQualityDto
import java.time.Instant

/*
 * `/weather/air` DTO → 도메인 변환.
 * 시각·플래그 문자열을 읽을 수 없으면 예외를 던진다 (기본값으로 채우지 않음).
 */

internal fun AirQualityDto.toDomain() = AirQualityApiResult(
    stationName = stationName,
    sidoName = sidoName,
    dataTime = Instant.parse(dataTime),
    pm10 = pm10,
    pm10Station = pm10Station,
    pm10GradeAirKorea = pm10GradeAirKorea,
    pm10Flag = MeasurementFlag.valueOf(pm10Flag),
    pm25 = pm25,
    pm25Station = pm25Station,
    pm25GradeAirKorea = pm25GradeAirKorea,
    pm25Flag = MeasurementFlag.valueOf(pm25Flag),
    khaiValue = khaiValue,
    khaiGrade = khaiGrade,
    so2 = so2,
    so2GradeAirKorea = so2GradeAirKorea,
    so2Flag = MeasurementFlag.valueOf(so2Flag),
    co = co,
    coGradeAirKorea = coGradeAirKorea,
    coFlag = MeasurementFlag.valueOf(coFlag),
    o3 = o3,
    o3GradeAirKorea = o3GradeAirKorea,
    o3Flag = MeasurementFlag.valueOf(o3Flag),
    no2 = no2,
    no2GradeAirKorea = no2GradeAirKorea,
    no2Flag = MeasurementFlag.valueOf(no2Flag),
)

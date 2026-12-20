package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQualityApiResult
import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.ParticulateMeasurement
import seriouschoi.aircheck.core.domain.repository.AirMeasurementRepository
import javax.inject.Inject

/** 한 지역의 공기질 조회 UseCase. 예보와 별개 API라서 따로 실패한다. */
@Deprecated("호출하는 API의 응답 구조가 바뀌어 실패함 (서버 #211). 대체: GetWeatherSummaryUseCase")
class GetAirQualityUseCase @Inject constructor(
    private val repository: AirMeasurementRepository,
) {
    suspend operator fun invoke(lat: Double, lng: Double): Result<AirQualityInfo> =
        repository.fetch(lat, lng).map { it.toAirQualityInfo() }
}

private fun AirQualityApiResult.toAirQualityInfo() = AirQualityInfo(
    measuredAt = dataTime,
    mainStation = stationName,
    pm10 = ParticulateMeasurement(value = pm10, station = pm10Station, grade = pm10Grade),
    pm25 = ParticulateMeasurement(value = pm25, station = pm25Station, grade = pm25Grade),
    so2 = GasMeasurement(value = so2, grade = so2Grade),
    co = GasMeasurement(value = co, grade = coGrade),
    o3 = GasMeasurement(value = o3, grade = o3Grade),
    no2 = GasMeasurement(value = no2, grade = no2Grade),
)

package seriouschoi.aircheck.core.domain.model.v2.weather

import org.junit.Test

/** AirMeasurement 계약 */
class AirMeasurementTest {

    @Test(expected = IllegalArgumentException::class)
    fun `grade가 1~4 밖이면 만들 때 실패한다`() {
        AirMeasurement(AirPollutant.PM25, 38.0, grade = 5)
    }
}

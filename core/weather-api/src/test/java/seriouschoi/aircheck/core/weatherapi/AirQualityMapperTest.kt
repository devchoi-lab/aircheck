package seriouschoi.aircheck.core.weatherapi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.api.air.MeasurementFlag
import seriouschoi.aircheck.core.weatherapi.TestResponses.json
import seriouschoi.aircheck.core.weatherapi.dto.AirQualityDto
import java.time.Instant

/** `/weather/air` 응답 JSON → 도메인 모델 계약 */
class AirQualityMapperTest {

    @Test
    fun `대기질 응답의 측정 시각과 플래그를 읽는다`() {
        val air = json.decodeFromString<AirQualityDto>(TestResponses.read("air.json")).toDomain()

        assertEquals(Instant.parse("2026-12-01T02:00:00Z"), air.dataTime)
        assertNull(air.pm25)
        assertEquals(MeasurementFlag.EQUIPMENT_CHECK, air.pm25Flag)
    }
}

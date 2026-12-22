package seriouschoi.aircheck.core.weatherapi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.weatherapi.TestResponses.json
import seriouschoi.aircheck.core.weatherapi.dto.WeatherSummaryDto
import java.time.Instant
import java.time.LocalDate

/** `/weather/summary` 응답 JSON → 도메인 모델 계약 */
class WeatherSummaryMapperTest {

    @Test
    fun `WeatherSummary의 current, hourly, daily, air를 읽는다`() {
        val summary = parse(TestResponses.read("summary.json"))

        val noon = Instant.parse("2026-12-21T03:00:00Z")
        assertEquals("명동", summary.locationName)
        assertEquals(
            WeatherSummary.Current(noon, WeatherCondition.MOSTLY_CLOUDY, 3.2, feelsLike = null),
            summary.current,
        )
        assertEquals(
            listOf(WeatherSummary.Hourly(noon, WeatherCondition.RAIN_SNOW, 3.0, -1.2)),
            summary.hourly,
        )
        assertEquals(
            listOf(
                WeatherSummary.Daily(
                    date = LocalDate.of(2026, 12, 21),
                    condition = WeatherCondition.SNOW,
                    precipitationProbability = 70,
                    minTemperature = -4.0,
                    maxTemperature = 6.0,
                ),
            ),
            summary.daily,
        )
        assertEquals(AirMeasurement(AirPollutant.PM25, 38.0, 3), summary.air!!.worst)
        assertEquals(AirPollutant.entries, summary.air!!.measurements.map { it.pollutant })
        assertEquals(emptyList<WeatherSummary.Error>(), summary.errors)
    }

    @Test
    fun `서버가 일부를 못 가져오면 그 항목은 비고 errors에 담긴다`() {
        val summary = parse(TestResponses.read("summary-partial.json"))

        assertNull(summary.current)
        assertNull(summary.air)
        assertEquals(
            listOf(WeatherSummary.Error.ULTRA_SRT_NCST, WeatherSummary.Error.AIR_QUALITY),
            summary.errors,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `모르는 날씨 이름이 오면 기본값으로 채우지 않고 실패한다`() {
        parse(TestResponses.read("summary.json").replace("MOSTLY_CLOUDY", "TYPHOON"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `AirMeasurement grade가 1~4 밖이면 기본값으로 채우지 않고 실패한다`() {
        parse(TestResponses.read("summary.json").replace("\"grade\": 3", "\"grade\": 5"))
    }

    private fun parse(body: String): WeatherSummary =
        json.decodeFromString<WeatherSummaryDto>(body).toDomain()
}

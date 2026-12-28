package seriouschoi.aircheck.core.weatherapi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.weatherapi.TestResponses.json
import seriouschoi.aircheck.core.weatherapi.dto.SummaryHourlyDto
import seriouschoi.aircheck.core.weatherapi.dto.WeatherSummaryDto
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** `/weather/summary` 응답 JSON → 도메인 모델 계약 */
class WeatherSummaryMapperTest {

    @Test
    fun `WeatherSummary의 current, hourly, daily, air를 읽는다`() {
        val summary = parse(TestResponses.read("summary.json"))

        val noon = Instant.parse("2026-12-21T03:00:00Z")
        assertEquals("명동", summary.locationName)
        assertEquals(ZoneId.of("Asia/Seoul"), summary.timeZone)
        assertEquals(LocalDate.of(2026, 12, 21), summary.today)
        assertEquals(
            CurrentWeather(noon, WeatherCondition.MOSTLY_CLOUDY, 3.2, feelsLike = null),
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

    /** JSON 글자를 바꾸지 않고 DTO를 직접 만든다. 응답 파일이 바뀌어도 이 테스트의 뜻은 그대로다 */
    @Test(expected = IllegalArgumentException::class)
    fun `모르는 condition 이름이 오면 기본값으로 채우지 않고 실패한다`() {
        WeatherSummaryDto(
            locationName = "명동",
            timeZone = "Asia/Seoul",
            today = "2026-12-21",
            hourly = listOf(SummaryHourlyDto(time = "2026-12-21T03:00:00Z", condition = "TYPHOON")),
            daily = emptyList(),
            errors = emptyList(),
        ).toDomain()
    }

    private fun parse(body: String): WeatherSummary =
        json.decodeFromString<WeatherSummaryDto>(body).toDomain()
}

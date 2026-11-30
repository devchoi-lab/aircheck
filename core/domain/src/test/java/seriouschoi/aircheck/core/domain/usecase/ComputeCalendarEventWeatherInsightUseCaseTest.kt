package seriouschoi.aircheck.core.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.CalendarEvent
import seriouschoi.aircheck.core.domain.model.CalendarEventWeatherSnapshot
import seriouschoi.aircheck.core.domain.model.DayLabel
import seriouschoi.aircheck.core.domain.model.HourlyForecast
import seriouschoi.aircheck.core.domain.model.ResolvedEventLocation
import seriouschoi.aircheck.core.domain.model.WeatherCondition
import seriouschoi.aircheck.core.domain.model.WeatherData
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 계약: 일정이 오늘 차지하는 시간대의 예보만 쓴다.
 * 체감온도를 "그 시각 = 온도" 로 두고, 고른 예보 구간을 min/maxFeelsLike 로 확인한다.
 */
class ComputeCalendarEventWeatherInsightUseCaseTest {

    private val useCase = ComputeCalendarEventWeatherInsightUseCase()
    private val today = LocalDate.of(2026, 11, 30)

    @Test
    fun `일반 일정은 시작 시각부터 끝 시각 전까지의 예보를 쓴다`() {
        val insight = useCase(snapshot(timed(today.at(14), today.at(17))), today)

        assertEquals(14, insight.minFeelsLike)
        assertEquals(16, insight.maxFeelsLike)
    }

    @Test
    fun `종일 일정은 하루 전체 예보를 쓴다`() {
        val event = CalendarEvent(1, "종일", null, today.at(0), today.plusDays(1).at(0), isAllDay = true)

        val insight = useCase(snapshot(event), today)

        assertEquals(0, insight.minFeelsLike)
        assertEquals(23, insight.maxFeelsLike)
    }

    @Test
    fun `어제 시작해 오늘 끝나는 일정은 0시부터 끝 시각까지만 쓴다`() {
        val insight = useCase(snapshot(timed(today.minusDays(1).at(23), today.at(2))), today)

        assertEquals(0, insight.minFeelsLike)
        assertEquals(1, insight.maxFeelsLike)
    }

    @Test
    fun `오늘 시작해 내일 끝나는 일정은 시작 시각부터 24시까지 쓴다`() {
        val insight = useCase(snapshot(timed(today.at(22), today.plusDays(1).at(2))), today)

        assertEquals(22, insight.minFeelsLike)
        assertEquals(23, insight.maxFeelsLike)
    }

    // ── helpers ────────────────────────────────────────────────────────────

    private fun LocalDate.at(hour: Int): LocalDateTime = atTime(hour, 0)

    private fun timed(start: LocalDateTime, end: LocalDateTime) =
        CalendarEvent(1, "일정", null, start, end, isAllDay = false)

    private fun snapshot(event: CalendarEvent) = CalendarEventWeatherSnapshot(
        event = event,
        resolvedLocation = ResolvedEventLocation("1168010100", "역삼동", ResolvedEventLocation.Source.CURRENT_LOCATION),
        weatherData = weatherWithHourlyFeelsLikeEqualToHour(),
        airQuality = null,
    )

    /** 0시~23시 예보. 각 시각의 체감온도 = 그 시각 숫자. */
    private fun weatherWithHourlyFeelsLikeEqualToHour() = WeatherData(
        temperature = 0.0,
        feelsLike = 0.0,
        precipitation = 0.0,
        precipitationProbability = 0,
        snowfallProbability = 0,
        condition = WeatherCondition.CLEAR_DAY,
        cloudCover = 0,
        isDay = true,
        hourlyForecast = (0..23).map { hour ->
            HourlyForecast(
                hour = "${hour}시",
                dayLabel = DayLabel.Today,
                temperature = hour.toDouble(),
                feelsLike = hour.toDouble(),
                precipitationProbability = 0,
                snowfall = 0.0,
                condition = WeatherCondition.CLEAR_DAY,
            )
        },
    )
}

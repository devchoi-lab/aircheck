package seriouschoi.aircheck.feature.weather.ui.v2.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/** WeatherSummary → WeatherSummaryUiState 계약 */
class WeatherSummaryStateMapperTest {

    @Test
    fun `WeatherSummary가 모두 비어 있으면 content 없이 locationName과 weather_summary_error다`() {
        val state = WeatherSummaryUiState().withResult(Result.success(EMPTY_SUMMARY), TODAY)

        assertNull(state.content)
        assertEquals(UiText.DynamicString("역삼동"), state.locationName)
        assertEquals(R.string.weather_summary_error, state.error.resId())
    }

    @Test
    fun `errors가 있어도 받은 것이 있으면 content를 보여 주고 weather_summary_partial_error를 붙인다`() {
        val summary = testSummary(
            current = null,
            errors = listOf(WeatherSummary.Error.ULTRA_SRT_NCST),
        )

        val state = WeatherSummaryUiState().withResult(Result.success(summary), TODAY)

        assertEquals(ConditionState.UNKNOWN, state.content!!.current.condition)
        assertEquals(R.string.weather_summary_partial_error, state.error.resId())
    }

    @Test
    fun `CurrentState의 기온은 반올림하고, maxTemperature·minTemperature는 오늘의 daily, airGrade는 worst에서`() {
        val current = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), TODAY)
            .content!!.current

        assertEquals(3, current.temperature.arg())
        assertEquals(6, current.maxTemperature.arg())
        assertEquals(-4, current.minTemperature.arg())
        assertEquals(AirGradeState.HARMFUL, current.airGrade)
    }

    @Test
    fun `daily에 오늘이 없으면 maxTemperature·minTemperature는 비고 첫 날도 오늘로 표시하지 않는다`() {
        val afterShortForecast = testSummary(daily = listOf(testDaily(date = TODAY.plusDays(3))))

        val content = WeatherSummaryUiState()
            .withResult(Result.success(afterShortForecast), TODAY)
            .content!!

        assertEquals(UiText.Empty, content.current.maxTemperature)
        assertEquals(UiText.Empty, content.current.minTemperature)
        assertTrue(content.daily.first().dayOfWeek is UiText.DateTime)
    }

    @Test
    fun `새로고침이 실패하면 받아 둔 locationName과 content를 남기고 weather_summary_error를 붙인다`() {
        val loaded = WeatherSummaryUiState().withResult(Result.success(testSummary()), TODAY)

        val failed = loaded.startLoading()
            .withResult(Result.failure(IllegalStateException("네트워크 실패")), TODAY)

        assertEquals(loaded.locationName, failed.locationName)
        assertEquals(loaded.content, failed.content)
        assertEquals(R.string.weather_summary_error, failed.error.resId())
    }

    private fun UiText?.resId(): Int = (this as UiText.StringResource).resId

    private fun UiText.arg(): Any = (this as UiText.StringResource).args.single()
}

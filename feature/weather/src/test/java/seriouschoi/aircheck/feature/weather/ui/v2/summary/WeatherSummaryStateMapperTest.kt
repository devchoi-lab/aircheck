package seriouschoi.aircheck.feature.weather.ui.v2.summary

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState
import java.time.Instant

/** WeatherSummary → WeatherSummaryUiState 계약 */
class WeatherSummaryStateMapperTest {

    @Test
    fun `locationName을 주면 그 이름을, null이면 서버가 준 locationName을 쓴다`() {
        val chosen = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), locationName = "고른동")
        val fromServer = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), locationName = null)

        assertEquals(UiText.DynamicString("고른동"), chosen.locationName)
        assertEquals(UiText.DynamicString("역삼동"), fromServer.locationName)
    }

    @Test
    fun `불러오는 중에도 지역 이름이 있다 - 고른 이름, 받아 둔 이름, 둘 다 없으면 현재 위치`() {
        val chosen = WeatherSummaryUiState().startLoading(locationName = "고른동")
        val current = WeatherSummaryUiState().startLoading(locationName = null)
        val refreshing = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), locationName = null)
            .startLoading(locationName = null)

        assertEquals(UiText.DynamicString("고른동"), chosen.locationName)
        assertEquals(R.string.label_current_location_name, current.locationName.resId())
        assertEquals(UiText.DynamicString("역삼동"), refreshing.locationName)
    }

    @Test
    fun `WeatherSummary가 모두 비어 있으면 content 없이 error는 LOAD_FAILED다`() {
        val state = WeatherSummaryUiState()
            .withResult(Result.success(EMPTY_SUMMARY), locationName = null)

        assertNull(state.content)
        assertEquals(WeatherSummaryUiState.Error.LOAD_FAILED, state.error)
    }

    @Test
    fun `errors가 있어도 받은 것이 있으면 content를 보여 주고 error는 PARTIAL이다`() {
        val summary = testSummary(
            current = null,
            errors = listOf(WeatherSummary.Error.ULTRA_SRT_NCST),
        )

        val state = WeatherSummaryUiState()
            .withResult(Result.success(summary), locationName = null)

        assertEquals(ConditionState.UNKNOWN, state.content!!.current.condition)
        assertEquals(WeatherSummaryUiState.Error.PARTIAL, state.error)
    }

    @Test
    fun `CurrentState의 기온은 반올림하고, maxTemperature·minTemperature는 오늘의 daily, airGrade는 worst에서`() {
        val current = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), locationName = null)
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
            .withResult(Result.success(afterShortForecast), locationName = null)
            .content!!

        assertEquals(UiText.Empty, content.current.maxTemperature)
        assertEquals(UiText.Empty, content.current.minTemperature)
        assertTrue(content.daily.first().dayOfWeek is UiText.DateTime)
    }

    @Test
    fun `오늘은 기기 날짜가 아니라 WeatherSummary의 today로 정한다`() {
        val summary = testSummary(
            today = TODAY.plusDays(1),
            daily = listOf(testDaily(date = TODAY), testDaily(date = TODAY.plusDays(1), max = 9.0)),
        )

        val content = WeatherSummaryUiState()
            .withResult(Result.success(summary), locationName = null)
            .content!!

        assertEquals(9, content.current.maxTemperature.arg())
        assertTrue(content.daily[0].dayOfWeek is UiText.DateTime)
        assertTrue(content.daily[1].dayOfWeek is UiText.StringResource)
    }

    @Test
    fun `시간별 시각은 "N시"이고, 자정은 today 기준 내일·모레다`() {
        // TODAY(12/22) 한국 시간 23시부터 다음다음 날 0시까지
        val hours = listOf(
            "2026-12-22T14:00:00Z", // 23시
            "2026-12-22T15:00:00Z", // 12/23 0시
            "2026-12-23T15:00:00Z", // 12/24 0시
        ).map { WeatherSummary.Hourly(Instant.parse(it), null, null, null) }

        val labels = WeatherSummaryUiState()
            .withResult(Result.success(testSummary(hourly = hours)), locationName = null)
            .content!!.hourly.map { it.time as UiText.StringResource }

        assertEquals(R.string.format_hour, labels[0].resId)
        assertEquals(23, labels[0].args.single())
        assertEquals(R.string.date_tomorrow, labels[1].resId)
        assertEquals(R.string.date_day_after_tomorrow, labels[2].resId)
    }

    @Test
    fun `새로고침이 실패하면 받아 둔 content를 남기고 error는 LOAD_FAILED다`() {
        val loaded = WeatherSummaryUiState()
            .withResult(Result.success(testSummary()), locationName = null)

        val failed = loaded.startLoading(locationName = null)
            .withResult(
                Result.failure(IllegalStateException("네트워크 실패")),
                locationName = null,
            )

        assertEquals(loaded.content, failed.content)
        assertEquals(WeatherSummaryUiState.Error.LOAD_FAILED, failed.error)
    }

    private fun UiText.arg(): Any = (this as UiText.StringResource).args.single()

    private fun UiText?.resId(): Int = (this as UiText.StringResource).resId
}

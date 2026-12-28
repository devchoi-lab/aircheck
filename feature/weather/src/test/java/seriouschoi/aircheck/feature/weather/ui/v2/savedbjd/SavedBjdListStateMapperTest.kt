package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState
import java.time.Instant

/** 관리 화면 상태 변화 계약 (#236, #243) */
class SavedBjdListStateMapperTest {

    private val state = SavedBjdListUiState(
        items = listOf("a", "b", "c", "d").map {
            SavedBjdItem(code = it, dongName = it, regionLabel = "", lat = 37.5, lng = 127.0)
        },
    )

    @Test
    fun `fromCode인 동이 toCode인 동 자리로 가고 나머지 순서는 그대로다`() {
        assertEquals(listOf("b", "c", "a", "d"), state.moved("a", "c").codes())
        assertEquals(listOf("a", "d", "b", "c"), state.moved("d", "b").codes())
    }

    @Test
    fun `없는 코드면 목록을 바꾸지 않는다`() {
        assertEquals(state, state.moved("a", "x"))
    }

    @Test
    fun `목록을 보여 주는 중에 다시 읽기 시작해도 목록을 비우지 않는다`() {
        val shown = state.copy(status = SavedBjdListUiState.Status.LOADED)

        assertEquals(shown, shown.loading())
    }

    @Test
    fun `새 목록이 와도 이미 받은 날씨는 남고, 목록에 새로 들어온 동만 날씨를 받을 동이다`() {
        val withWeather = state.withSaved(listOf(bjd("a"), bjd("b")))
            .withWeather("a", Result.success(currentWeather(WeatherCondition.SNOW, -1.4)))
        val list = listOf(bjd("b"), bjd("a"), bjd("e"))

        val next = withWeather.withSaved(list)

        assertEquals(ConditionState.SNOW, withWeather.weatherOf("a")?.condition)
        assertSame(withWeather.weatherOf("a"), next.weatherOf("a"))
        assertEquals(null, next.weatherOf("e"))
        assertEquals(listOf("e"), withWeather.newOnes(list).map { it.code })
    }

    @Test
    fun `날씨를 받지 못했거나 그사이 지운 동이면 상태를 바꾸지 않는다`() {
        val failure: Result<CurrentWeather> = Result.failure(IllegalStateException())

        assertEquals(state, state.withWeather("a", failure))
        assertEquals(state, state.withWeather("x", Result.success(currentWeather(null, null))))
    }

    private fun SavedBjdListUiState.codes(): List<String> = items.map { it.code }

    private fun SavedBjdListUiState.weatherOf(code: String): SavedBjdWeather? =
        items.first { it.code == code }.weather

    private fun bjd(code: String) = SavedBjd(code, "", "", code, lat = 37.5, lng = 127.0)

    private fun currentWeather(condition: WeatherCondition?, temperature: Double?) =
        CurrentWeather(Instant.parse("2026-12-28T03:00:00Z"), condition, temperature, null)
}

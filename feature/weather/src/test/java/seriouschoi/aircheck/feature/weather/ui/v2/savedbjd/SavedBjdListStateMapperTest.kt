package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import org.junit.Assert.assertEquals
import org.junit.Test

/** 관리 화면 상태 변화 계약 (#236) */
class SavedBjdListStateMapperTest {

    private val state = SavedBjdListUiState(
        items = listOf("a", "b", "c", "d").map {
            SavedBjdItem(code = it, dongName = it, regionLabel = "")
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

    private fun SavedBjdListUiState.codes(): List<String> = items.map { it.code }
}

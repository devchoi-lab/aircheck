package seriouschoi.aircheck.feature.weather.ui.v2.pager

import org.junit.Assert.assertEquals
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd

/** 페이저 상태 변화 계약 (#270) */
class WeatherPagerStateMapperTest {

    @Test
    fun `현재 위치가 언제나 첫 페이지이고, 저장한 동은 저장 순서대로 뒤에 붙는다`() {
        val saved: List<SavedBjd> = listOf("b", "a").map {
            SavedBjd(
                code = it,
                doName = "",
                sigunguName = "",
                dongName = it,
                lat = 37.5,
                lng = 127.0,
            )
        }

        val loaded: WeatherPagerUiState = WeatherPagerUiState().withSaved(saved)
        val failed: WeatherPagerUiState = loaded.loadFailed()

        assertEquals(
            listOf(PagerPage.CurrentLocation.key, "saved-b", "saved-a"),
            loaded.pages.map { it.key },
        )
        assertEquals(PagerPage.CurrentLocation, failed.pages.first())
    }
}

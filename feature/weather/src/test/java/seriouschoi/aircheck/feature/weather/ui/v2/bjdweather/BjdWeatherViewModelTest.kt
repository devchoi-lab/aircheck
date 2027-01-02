@file:OptIn(ExperimentalCoroutinesApi::class)

package seriouschoi.aircheck.feature.weather.ui.v2.bjdweather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.FakeWeatherSummaryRepository
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.MutableClock
import seriouschoi.aircheck.feature.weather.ui.v2.summary.RELOAD_AFTER
import java.time.Duration
import java.time.Instant

/**
 * 계약: 페이지에 돌아와 Show가 다시 와도 받은 지 30분이 안 됐으면 다시 받지 않는다.
 * 직접 새로고침하면 시간과 상관없이 다시 받는다 (#306)
 */
class BjdWeatherViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = MutableClock(Instant.parse("2026-12-22T03:00:00Z"))
    private val repository = FakeWeatherSummaryRepository()
    private val show = BjdWeatherIntent.Show(LatLng(lat = 37.5, lng = 127.0), dongName = "역삼동")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `같은 동은 30분이 안 됐으면 그대로, 30분이 되면 다시 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(show)
        advanceUntilIdle()

        clock.advance(RELOAD_AFTER.minusSeconds(1))
        viewModel.onIntent(show)
        advanceUntilIdle()
        assertEquals(1, repository.requests.size)

        clock.advance(Duration.ofSeconds(1))
        viewModel.onIntent(show)
        advanceUntilIdle()
        assertEquals(2, repository.requests.size)
    }

    @Test
    fun `새로고침은 받은 지 얼마 안 됐어도 다시 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(show)
        advanceUntilIdle()

        viewModel.onIntent(BjdWeatherIntent.Refresh)
        advanceUntilIdle()
        assertEquals(2, repository.requests.size)
    }

    private fun viewModel() = BjdWeatherViewModel(GetWeatherSummaryUseCase(repository), clock)
}

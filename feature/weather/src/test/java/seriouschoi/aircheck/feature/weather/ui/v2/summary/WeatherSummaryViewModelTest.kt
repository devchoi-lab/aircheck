@file:OptIn(ExperimentalCoroutinesApi::class)

package seriouschoi.aircheck.feature.weather.ui.v2.summary

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.domain.repository.WeatherSummaryRepository
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * 계약: 페이지에 돌아와 Show가 다시 와도 받은 지 30분이 안 됐으면 다시 받지 않는다.
 * 직접 새로고침하면 시간과 상관없이 다시 받는다 (#306).
 * 바깥이 새로고침 번호를 올리면 좌표가 바뀌어도 이전 내용을 남긴 채 다시 받는다 (#310)
 */
class WeatherSummaryViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = MutableClock(Instant.parse("2026-12-22T03:00:00Z"))
    private val repository = CountingWeatherSummaryRepository()
    private val show = WeatherSummaryIntent.Show(lat = 37.5, lng = 127.0, locationName = "역삼동")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `같은 위치는 30분이 안 됐으면 그대로, 30분이 되면 다시 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(show)
        advanceUntilIdle()

        clock.advance(RELOAD_AFTER.minusSeconds(1))
        viewModel.onIntent(show)
        advanceUntilIdle()
        assertEquals(1, repository.calls)

        clock.advance(Duration.ofSeconds(1))
        viewModel.onIntent(show)
        advanceUntilIdle()
        assertEquals(2, repository.calls)
    }

    @Test
    fun `새로고침은 받은 지 얼마 안 됐어도 다시 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(show)
        advanceUntilIdle()

        viewModel.onIntent(WeatherSummaryIntent.Refresh)
        advanceUntilIdle()
        assertEquals(2, repository.calls)
    }

    @Test
    fun `새로고침 번호가 오르면 좌표가 바뀌어도 이전 내용을 남긴 채 다시 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel()
        viewModel.onIntent(show)
        advanceUntilIdle()

        repository.hold = CompletableDeferred()
        viewModel.onIntent(show.copy(lat = 37.5001, refreshKey = 1))
        runCurrent()
        assertEquals(2, repository.calls)
        assertNotNull(viewModel.state.value.content)
        assertTrue(viewModel.state.value.isLoading)
    }

    private fun viewModel() = WeatherSummaryViewModel(GetWeatherSummaryUseCase(repository), clock)
}

/**
 * 늘 빠짐없이 받은 요약을 돌려주고, 몇 번 불렸는지 센다.
 * [hold]가 있으면 그 신호가 올 때까지 돌려주지 않는다. 받는 중 상태를 보려고 쓴다
 */
private class CountingWeatherSummaryRepository : WeatherSummaryRepository {
    var calls = 0
        private set
    var hold: CompletableDeferred<Unit>? = null

    override suspend fun fetch(lat: Double, lng: Double): Result<WeatherSummary> {
        calls++
        hold?.await()
        return Result.success(testSummary())
    }
}

/** 테스트에서 시간을 옮기는 시계 */
private class MutableClock(private var now: Instant) : Clock() {
    fun advance(duration: Duration) {
        now += duration
    }

    override fun instant(): Instant = now

    override fun getZone(): ZoneId = ZoneOffset.UTC

    override fun withZone(zone: ZoneId): Clock = throw UnsupportedOperationException()
}

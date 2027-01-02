@file:OptIn(ExperimentalCoroutinesApi::class)

package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentLocationUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.FakeWeatherSummaryRepository
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.MutableClock
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import java.time.Instant

/**
 * 계약 (#269, #310)
 * - 위치를 못 찾으면 실패를 보이고, 다시 시도하면 다시 찾는다
 * - 당기면 위치부터 다시 찾고, 찾은 곳의 날씨를 받는다
 * - 다시 찾다 실패해도 이전 날씨는 남긴다
 */
class CurrentLocationViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val weather = FakeWeatherSummaryRepository()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `실패 후 다시 시도하면 다시 찾아서 그 위치의 날씨를 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel(listOf(FAILED, SEOUL))
        advanceUntilIdle()
        assertEquals(LOCATE_FAILED, viewModel.state.value.error)

        viewModel.onIntent(CurrentLocationIntent.Refresh)
        advanceUntilIdle()
        assertNull(viewModel.state.value.error)
        assertEquals(listOf(LatLng(37.5665, 126.978)), weather.requests)
    }

    @Test
    fun `당기면 위치를 다시 찾고 새 위치의 날씨를 받는다`() = runTest(dispatcher) {
        val viewModel = viewModel(listOf(SEOUL, MYEONGDONG))
        advanceUntilIdle()

        viewModel.onIntent(CurrentLocationIntent.Refresh)
        advanceUntilIdle()
        assertEquals(LatLng(37.5636, 126.985), weather.requests.last())
    }

    @Test
    fun `다시 찾다 실패하면 이전 날씨를 남기고 실패를 알린다`() = runTest(dispatcher) {
        val viewModel = viewModel(listOf(SEOUL, FAILED))
        advanceUntilIdle()

        viewModel.onIntent(CurrentLocationIntent.Refresh)
        advanceUntilIdle()
        val state = viewModel.state.value
        assertEquals(LOCATE_FAILED, state.error)
        assertNotNull(state.content)
        assertEquals(1, weather.requests.size)
    }

    private fun viewModel(locations: List<Result<Coordinate>>) = CurrentLocationViewModel(
        GetCurrentLocationUseCase(FakeCurrentLocationRepository(locations)),
        GetWeatherSummaryUseCase(weather),
        MutableClock(Instant.parse("2026-12-22T03:00:00Z")),
    )

    private companion object {
        val LOCATE_FAILED = WeatherSummaryUiState.Error.LOCATE_FAILED
        val FAILED = Result.failure<Coordinate>(IllegalStateException("현재 위치를 얻지 못했다"))
        val SEOUL = Result.success(Coordinate(latitude = 37.5665, longitude = 126.978))
        val MYEONGDONG = Result.success(Coordinate(latitude = 37.5636, longitude = 126.985))
    }
}

/** 부를 때마다 [results]를 차례로 돌려준다 */
private class FakeCurrentLocationRepository(
    results: List<Result<Coordinate>>,
) : CurrentLocationRepository {
    private val queue = ArrayDeque(results)

    override suspend fun current(): Result<Coordinate> = queue.removeFirst()
}

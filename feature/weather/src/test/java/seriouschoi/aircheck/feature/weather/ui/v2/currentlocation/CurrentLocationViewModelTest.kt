@file:OptIn(ExperimentalCoroutinesApi::class)

package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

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
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentLocationUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng

/**
 * 계약: 위치를 못 찾으면 실패를 보이고, 다시 시도하면 다시 찾는다 (#269).
 * 좌표를 얻은 뒤 당기면 이전 좌표를 둔 채 다시 찾는다 (#310)
 */
class CurrentLocationViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `실패 후 다시 시도하면 다시 찾아서 좌표를 보인다`() = runTest(dispatcher) {
        val repository = FakeCurrentLocationRepository(
            listOf(
                Result.failure(IllegalStateException("현재 위치를 얻지 못했다")),
                Result.success(seoul),
            ),
        )
        val viewModel = CurrentLocationViewModel(GetCurrentLocationUseCase(repository))

        advanceUntilIdle()
        assertEquals(CurrentLocationUiState.Failed, viewModel.state.value)

        viewModel.onIntent(CurrentLocationIntent.Retry)
        advanceUntilIdle()
        assertEquals(
            CurrentLocationUiState.Located(LatLng(37.5665, 126.978)),
            viewModel.state.value,
        )
    }

    @Test
    fun `당기면 찾는 동안 이전 좌표를 두고, 찾으면 새 좌표와 새로고침 번호를 보인다`() = runTest(dispatcher) {
        val gangnam = Coordinate(latitude = 37.4979, longitude = 127.0276)
        val gate = CompletableDeferred<Unit>()
        val repository = FakeCurrentLocationRepository(
            listOf(Result.success(seoul), Result.success(gangnam)),
            gateBeforeCall = 2 to gate,
        )
        val viewModel = CurrentLocationViewModel(GetCurrentLocationUseCase(repository))
        advanceUntilIdle()

        viewModel.onIntent(CurrentLocationIntent.Refresh)
        runCurrent()
        assertEquals(
            CurrentLocationUiState.Located(LatLng(37.5665, 126.978), relocating = true),
            viewModel.state.value,
        )

        gate.complete(Unit)
        advanceUntilIdle()
        assertEquals(
            CurrentLocationUiState.Located(LatLng(37.4979, 127.0276), refreshKey = 1),
            viewModel.state.value,
        )
    }

    @Test
    fun `당겨서 못 찾으면 이전 좌표를 두고 실패만 알린다`() = runTest(dispatcher) {
        val repository = FakeCurrentLocationRepository(
            listOf(
                Result.success(seoul),
                Result.failure(IllegalStateException("현재 위치를 얻지 못했다")),
            ),
        )
        val viewModel = CurrentLocationViewModel(GetCurrentLocationUseCase(repository))
        advanceUntilIdle()

        viewModel.onIntent(CurrentLocationIntent.Refresh)
        advanceUntilIdle()
        assertEquals(
            CurrentLocationUiState.Located(LatLng(37.5665, 126.978), relocateFailed = true),
            viewModel.state.value,
        )
    }

    private val seoul = Coordinate(latitude = 37.5665, longitude = 126.978)
}

/**
 * 부를 때마다 [results]를 차례로 돌려준다.
 * [gateBeforeCall]의 번째(1부터) 부를 때는 그 신호가 올 때까지 기다린다. 찾는 중 상태를 보려고 쓴다
 */
private class FakeCurrentLocationRepository(
    results: List<Result<Coordinate>>,
    private val gateBeforeCall: Pair<Int, CompletableDeferred<Unit>>? = null,
) : CurrentLocationRepository {
    private val queue = ArrayDeque(results)
    private var calls = 0

    override suspend fun current(): Result<Coordinate> {
        calls++
        gateBeforeCall?.let { (call, gate) -> if (call == calls) gate.await() }
        return queue.removeFirst()
    }
}

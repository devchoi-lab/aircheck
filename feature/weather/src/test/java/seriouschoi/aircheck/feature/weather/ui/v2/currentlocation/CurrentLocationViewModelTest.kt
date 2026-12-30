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
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentLocationUseCase

/** 계약: 위치를 못 찾으면 실패를 보이고, 다시 시도하면 다시 찾는다 (#269) */
class CurrentLocationViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `실패 후 다시 시도하면 다시 찾아서 좌표를 보인다`() = runTest(dispatcher) {
        val seoul = Coordinate(latitude = 37.5665, longitude = 126.978)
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
        assertEquals(CurrentLocationUiState.Located(37.5665, 126.978), viewModel.state.value)
    }
}

/** 부를 때마다 [results]를 차례로 돌려준다 */
private class FakeCurrentLocationRepository(
    results: List<Result<Coordinate>>,
) : CurrentLocationRepository {
    private val queue = ArrayDeque(results)

    override suspend fun current(): Result<Coordinate> = queue.removeFirst()
}

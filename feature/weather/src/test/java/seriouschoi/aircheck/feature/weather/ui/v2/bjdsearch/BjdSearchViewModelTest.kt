package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import app.cash.turbine.test
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.usecase.v2.SearchBjdUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchUiState.Notice

/** 법정동 검색 화면 상태 계약 (#226) */
@OptIn(ExperimentalCoroutinesApi::class)
class BjdSearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBjdRepository()
    private lateinit var viewModel: BjdSearchViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        viewModel = BjdSearchViewModel(SearchBjdUseCase(repository))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `QueryChanged가 SEARCH_DEBOUNCE_MS 동안 멈추면 마지막 검색어로 한 번 검색해 items를 채운다`() =
        runTest(dispatcher) {
            viewModel.onIntent(BjdSearchIntent.QueryChanged("역"))
            advanceTimeBy(BjdSearchViewModel.SEARCH_DEBOUNCE_MS / 2)
            viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼 "))
            advanceUntilIdle()

            assertEquals(listOf("역삼"), repository.queries)
            assertEquals(
                BjdSearchUiState("역삼 ", listOf(YEOKSAM_ITEM), isLoading = false, notice = null),
                viewModel.state.value,
            )
        }

    @Test
    fun `isLoading 동안 이전 items를 남긴다`() = runTest(dispatcher) {
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
        advanceUntilIdle()

        repository.delayMs = 1_000
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼동"))
        advanceTimeBy(BjdSearchViewModel.SEARCH_DEBOUNCE_MS + 1)

        assertEquals(true, viewModel.state.value.isLoading)
        assertEquals(listOf(YEOKSAM_ITEM), viewModel.state.value.items)
    }

    @Test
    fun `결과가 비면 items를 비우고 notice는 NOT_FOUND`() = runTest(dispatcher) {
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
        advanceUntilIdle()

        repository.response = { Result.success(emptyList()) }
        viewModel.onIntent(BjdSearchIntent.QueryChanged("없는동"))
        advanceUntilIdle()

        assertEquals(emptyList<BjdAreaItem>(), viewModel.state.value.items)
        assertEquals(Notice.NOT_FOUND, viewModel.state.value.notice)
    }

    @Test
    fun `실패하면 notice는 FAILED, Retry하면 같은 검색어로 다시 검색`() = runTest(dispatcher) {
        repository.response = { Result.failure(RuntimeException("네트워크")) }
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
        advanceUntilIdle()
        assertEquals(Notice.FAILED, viewModel.state.value.notice)

        repository.response = { Result.success(listOf(YEOKSAM)) }
        viewModel.onIntent(BjdSearchIntent.Retry)
        advanceUntilIdle()

        assertEquals(listOf("역삼", "역삼"), repository.queries)
        assertEquals(listOf(YEOKSAM_ITEM), viewModel.state.value.items)
        assertEquals(null, viewModel.state.value.notice)
    }

    @Test
    fun `QueryChanged가 공백이면 검색하지 않고 바로 items를 비우고 notice는 HINT`() =
        runTest(dispatcher) {
            viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
            advanceUntilIdle()

            viewModel.onIntent(BjdSearchIntent.QueryChanged("  "))
            runCurrent()
            assertEquals(BjdSearchUiState("  ", notice = Notice.HINT), viewModel.state.value)

            advanceUntilIdle()
            assertEquals(listOf("역삼"), repository.queries)
        }

    @Test
    fun `검색 중에 query가 바뀌면 이전 검색 결과는 버린다`() = runTest(dispatcher) {
        repository.delayMs = 1_000
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
        advanceTimeBy(BjdSearchViewModel.SEARCH_DEBOUNCE_MS + 1)

        repository.response = { Result.success(emptyList()) }
        viewModel.onIntent(BjdSearchIntent.QueryChanged("없는동"))
        advanceUntilIdle()

        assertEquals(listOf("역삼", "없는동"), repository.queries)
        assertEquals(Notice.NOT_FOUND, viewModel.state.value.notice)
    }

    @Test
    fun `QueryChanged는 MAX_QUERY_LENGTH까지만 받는다`() = runTest(dispatcher) {
        val long = "가".repeat(SearchBjdUseCase.MAX_QUERY_LENGTH + 5)

        viewModel.onIntent(BjdSearchIntent.QueryChanged(long))
        runCurrent()

        assertEquals(SearchBjdUseCase.MAX_QUERY_LENGTH, viewModel.state.value.query.length)
    }

    @Test
    fun `isLoading 중에 AreaClicked해도 검색은 끝까지 가서 isLoading이 꺼진다`() =
        runTest(dispatcher) {
            viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
            advanceUntilIdle()

            repository.delayMs = 1_000
            viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼동"))
            advanceTimeBy(BjdSearchViewModel.SEARCH_DEBOUNCE_MS + 1)
            viewModel.onIntent(BjdSearchIntent.AreaClicked(YEOKSAM.code))
            advanceUntilIdle()

            assertEquals(false, viewModel.state.value.isLoading)
        }

    @Test
    fun `AreaClicked면 그 code의 BjdArea로 OpenArea`() = runTest(dispatcher) {
        viewModel.onIntent(BjdSearchIntent.QueryChanged("역삼"))
        advanceUntilIdle()

        viewModel.effects.test {
            viewModel.onIntent(BjdSearchIntent.AreaClicked(YEOKSAM.code))
            assertEquals(BjdSearchEffect.OpenArea(YEOKSAM), awaitItem())
        }
    }
}

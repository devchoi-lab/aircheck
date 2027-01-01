package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.SearchBjdUseCase
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/**
 * 법정동 검색 화면의 ViewModel. (#226)
 *
 * 입력이 [SEARCH_DEBOUNCE_MS] 동안 멈추면 검색한다. 글자를 치면 하던 검색은 바로 취소한다.
 *
 * Intent는 모두 [onIntent]로 받고, 검색만 채널로 보낸다.
 * - 글자 반영은 바로 한다. 입력창은 상태를 그대로 그려서, 반영이 늦으면 커서가 튀거나 한글 조합이
 *   깨질 수 있다
 * - 고르기는 바로 한다. 채널을 거치면 하던 검색을 취소해서 진행 표시가 켜진 채 남는다
 */
@HiltViewModel
internal class BjdSearchViewModel @Inject constructor(
    private val searchBjd: SearchBjdUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(BjdSearchState())

    /** 화면에는 UI 상태만 내보낸다. 이유는 [BjdSearchState] 참고 */
    val state: StateFlow<BjdSearchUiState> = _state
        .map { it.ui }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value.ui)

    private val _effects = Channel<BjdSearchEffect>(Channel.BUFFERED)
    val effects: Flow<BjdSearchEffect> = _effects.receiveAsFlow()

    private val searches = Channel<SearchTrigger>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            // 새 요청이 오면 기다리던 delay나 하던 검색이 취소된다. 그래서 delay가 곧 debounce다
            searches.receiveAsFlow().collectLatest { trigger ->
                if (trigger == SearchTrigger.QUERY_CHANGED) delay(SEARCH_DEBOUNCE_MS.milliseconds)
                search(_state.value.ui.query)
            }
        }
    }

    fun onIntent(intent: BjdSearchIntent) {
        when (intent) {
            is BjdSearchIntent.QueryChanged -> {
                changeQuery(intent.query)
                searches.trySend(SearchTrigger.QUERY_CHANGED)
            }

            BjdSearchIntent.Retry -> searches.trySend(SearchTrigger.RETRY)

            is BjdSearchIntent.AreaClicked -> openArea(intent.code)
        }
    }

    /** 붙여 넣은 글이 길면 앞부분만 쓴다. 서버가 긴 검색어에 400을 주기 때문이다 */
    private fun changeQuery(query: String) {
        val limited = query.take(SearchBjdUseCase.MAX_QUERY_LENGTH)
        _state.update {
            // 다 지우면 검색을 기다리지 않고 바로 안내 문구로 바꾼다
            if (limited.isBlank()) {
                it.cleared(limited)
            } else {
                it.copy(ui = it.ui.copy(query = limited))
            }
        }
    }

    /**
     * 고른 동을 연다.
     *
     * 목록에 없으면 무시한다. 누르는 순간 새 검색 결과가 와서 목록이 바뀐 경우로, 누른 줄이 이미
     * 화면에서 사라졌다. 오류가 아니라 정상적으로 생길 수 있는 순서라 예외를 던지지 않는다
     */
    private fun openArea(code: String) {
        val area = _state.value.areas.find { it.code == code } ?: return
        _effects.trySend(BjdSearchEffect.OpenArea(area))
    }

    private suspend fun search(query: String) {
        val keyword = query.trim()
        if (keyword.isEmpty()) return

        _state.update { it.startLoading() }
        val result = searchBjd(keyword)
        // 검색어가 바뀌면 이 검색은 취소되므로, 여기까지 왔으면 지금 검색어의 결과다
        _state.update { it.withResult(result) }
    }

    /** 검색을 일으키는 요청. [QUERY_CHANGED]는 입력이 멈출 때까지 기다린다 */
    private enum class SearchTrigger { QUERY_CHANGED, RETRY }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L
    }
}

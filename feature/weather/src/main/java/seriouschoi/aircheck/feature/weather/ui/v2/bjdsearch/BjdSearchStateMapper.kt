package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchUiState.Notice

/* 검색 상태 변화. ViewModel은 언제 바꿀지만 정하고, 어떻게 바뀌는지는 여기서 정한다 */

/** 검색어를 다 지움. 목록을 비우고 안내 문구 */
internal fun BjdSearchState.cleared(query: String): BjdSearchState =
    BjdSearchState(ui = BjdSearchUiState(query = query))

/** 검색 시작. 이전 목록은 남기고 문구는 지운다 */
internal fun BjdSearchState.startLoading(): BjdSearchState =
    copy(ui = ui.copy(isLoading = true, notice = null))

/**
 * 검색 결과 반영.
 *
 * - 결과 있음: 목록을 바꾼다
 * - 결과 없음, 실패: 목록을 비우고 문구. 실패했는데 이전 목록을 남기면 지금 검색어의 결과로 오해한다
 */
internal fun BjdSearchState.withResult(result: Result<List<BjdArea>>): BjdSearchState {
    val areas = result.getOrNull().orEmpty()
    val notice = when {
        result.isFailure -> Notice.FAILED
        areas.isEmpty() -> Notice.NOT_FOUND
        else -> null
    }
    return BjdSearchState(
        areas = areas,
        ui = ui.copy(items = areas.map { it.toItem() }, isLoading = false, notice = notice),
    )
}

private fun BjdArea.toItem() = BjdAreaItem(
    code = code,
    dongName = dongName,
    // 세종처럼 시군구가 없는 곳은 시도만 쓴다
    regionLabel = listOf(doName, sigunguName).filter { it.isNotBlank() }.joinToString(" "),
)

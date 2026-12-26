package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjd.SavedBjdListUiState.Mode
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjd.SavedBjdListUiState.Status

/* 관리 화면 상태 변화. ViewModel은 언제 바꿀지만 정하고, 어떻게 바뀌는지는 여기서 정한다 */

/** 목록 관찰 시작 */
internal fun SavedBjdListUiState.loading(): SavedBjdListUiState = copy(status = Status.LOADING)

/** 목록을 읽지 못함 */
internal fun SavedBjdListUiState.failed(): SavedBjdListUiState = copy(status = Status.FAILED)

/** 새 목록 반영. 다 지우면 편집할 게 없으니 보기 모드로 돌아간다 */
internal fun SavedBjdListUiState.withSaved(list: List<SavedBjd>): SavedBjdListUiState {
    val items: List<SavedBjdItem> = list.map { it.toItem() }
    return copy(
        items = items,
        status = Status.LOADED,
        mode = if (items.isEmpty()) Mode.VIEWING else mode,
    )
}

private fun SavedBjd.toItem(): SavedBjdItem = SavedBjdItem(
    code = code,
    dongName = dongName,
    // 검색 화면과 같은 규칙. 세종처럼 시군구가 없는 곳은 시도만 쓴다
    regionLabel = listOf(doName, sigunguName).filter { it.isNotBlank() }.joinToString(" "),
)

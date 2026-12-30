package seriouschoi.aircheck.feature.weather.ui.v2.pager

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd

/* 페이저 상태 변화. ViewModel은 언제 바꿀지만 정하고, 어떻게 바뀌는지는 여기서 정한다 */

/** 새 저장 목록 반영. 현재 위치 뒤에 저장한 순서대로 붙는다 */
internal fun WeatherPagerUiState.withSaved(list: List<SavedBjd>): WeatherPagerUiState =
    copy(pages = listOf(PagerPage.CurrentLocation) + list.map { it.toPage() })

/**
 * 저장 목록을 읽지 못함. 현재 위치는 목록과 상관없어서 그대로 두고, 그 뒤에 실패 페이지를 둔다.
 * 이미 보이던 동 페이지는 걷어 낸다. 지금 DB와 맞는지 알 수 없어서다
 */
internal fun WeatherPagerUiState.loadFailed(): WeatherPagerUiState =
    copy(pages = listOf(PagerPage.CurrentLocation, PagerPage.LoadFailed))

private fun SavedBjd.toPage(): PagerPage.Saved = PagerPage.Saved(
    code = code,
    dongName = dongName,
    lat = lat,
    lng = lng,
)

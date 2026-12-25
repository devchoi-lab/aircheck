package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea

/**
 * 법정동 검색 ViewModel이 관리하는 상태. (#226)
 *
 * 화면에는 [ui]만 내보낸다. 도메인 타입([BjdArea])은 화면에 넘기지 않고, 고른 동을 이동에 쓸 때
 * [areas]에서 찾는다.
 *
 * @param areas 지금 [ui]의 목록에 해당하는 검색 결과. [BjdSearchUiState.items]와 순서가 같다
 */
internal data class BjdSearchState(
    val areas: List<BjdArea> = emptyList(),
    val ui: BjdSearchUiState = BjdSearchUiState(),
)

/**
 * 법정동 검색 화면의 상태. (#226)
 *
 * - [isLoading]: 검색 중. 이전 [items]는 새 결과가 올 때까지 남긴다 (입력할 때마다 목록이 깜빡이지 않게)
 * - [notice]: 목록 대신 보일 문구. 있으면 [items]는 비어 있다
 *
 * @param query 검색창에 보이는 글자. 입력하는 대로 바로 바뀐다
 */
internal data class BjdSearchUiState(
    val query: String = "",
    val items: List<BjdAreaItem> = emptyList(),
    val isLoading: Boolean = false,
    val notice: Notice? = Notice.HINT,
) {
    /** 목록 대신 보일 문구. 글자는 화면이 정한다 */
    enum class Notice {
        /** 입력 전 안내 */
        HINT,

        /** 검색어에 맞는 동이 없음 */
        NOT_FOUND,

        /** 검색 실패 (네트워크 등). 다시 시도할 수 있다 */
        FAILED,
    }
}

/**
 * 결과 한 줄.
 *
 * @param code 법정동 코드. 목록 키와 고른 동을 찾는 데 쓴다
 * @param regionLabel "시도 시군구". 같은 이름의 동이 많아서(교동 18곳) 이 줄로 구분한다
 */
internal data class BjdAreaItem(
    val code: String,
    val dongName: String,
    val regionLabel: String,
)

/** 화면에서 일어나는 동작 */
internal sealed interface BjdSearchIntent {
    /** 검색창 글자가 바뀜 */
    data class QueryChanged(val query: String) : BjdSearchIntent

    /** 실패 후 다시 시도 */
    data object Retry : BjdSearchIntent

    /** 결과 한 줄을 고름 */
    data class AreaClicked(val code: String) : BjdSearchIntent
}

/** 화면 밖으로 알릴 일 */
internal sealed interface BjdSearchEffect {
    /** 고른 동으로 이동 */
    data class OpenArea(val area: BjdArea) : BjdSearchEffect
}

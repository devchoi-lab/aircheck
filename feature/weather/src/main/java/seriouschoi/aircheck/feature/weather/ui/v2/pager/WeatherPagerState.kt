package seriouschoi.aircheck.feature.weather.ui.v2.pager

/**
 * 날씨 페이저의 상태 (#270)
 *
 * @param pages 왼쪽부터 순서대로. 첫 페이지는 언제나 현재 위치다.
 *   현재 위치는 저장 목록과 상관없어서, 목록을 읽기 전에도 바로 보인다
 */
internal data class WeatherPagerUiState(
    val pages: List<PagerPage> = listOf(PagerPage.CurrentLocation),
)

/**
 * 페이지 하나.
 *
 * [key]는 페이저의 페이지 키이자 페이지 안 요약 화면 ViewModel의 키다.
 * 동을 지우거나 순서를 바꿔도 페이지와 ViewModel이 다른 동으로 섞이지 않게, 자리 대신 키로 찾는다
 */
internal sealed interface PagerPage {
    val key: String

    /** 현재 위치 날씨 */
    data object CurrentLocation : PagerPage {
        override val key: String = "current-location"
    }

    /**
     * 저장한 동의 날씨
     *
     * @param code 법정동 코드. 키에 쓴다
     * @param dongName 맨 위 줄에 쓴다
     */
    data class Saved(
        val code: String,
        val dongName: String,
        val lat: Double,
        val lng: Double,
    ) : PagerPage {
        override val key: String = "saved-$code"
    }

    /** 저장한 동 목록을 읽지 못함. 현재 위치 다음 페이지에 두고 다시 시도할 수 있다 */
    data object LoadFailed : PagerPage {
        override val key: String = "load-failed"
    }
}

/** 화면에서 일어나는 동작 */
internal sealed interface WeatherPagerIntent {
    /** 저장한 동 목록을 읽지 못한 뒤 다시 시도 */
    data object Retry : WeatherPagerIntent
}

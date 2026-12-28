package seriouschoi.aircheck.feature.weather.navigation.v2

import kotlinx.serialization.Serializable

/**
 * 새 날씨 화면의 네비게이션 라우트.
 * 옛 [seriouschoi.aircheck.feature.weather.navigation.WeatherRoute]와 따로 둔다
 */
sealed interface WeatherV2Route {
    /** 새 날씨 그래프. NavHost는 이 라우트로 그래프에 들어온다 */
    @Serializable
    data object Graph : WeatherV2Route

    /** 메인. 지금은 개발용 위치 하나의 요약 화면, 페이저가 생기면 페이저가 된다 (#220) */
    @Serializable
    data object Main : WeatherV2Route {
        /** 개발용 테스트 위치 (서울시청) */
        const val DEV_LAT = 37.5665
        const val DEV_LNG = 126.9780
    }

    /** 저장한 법정동 관리. 메인 화면이 정해지기 전까지 그래프의 시작 화면이다 (#235) */
    @Serializable
    data object SavedBjds : WeatherV2Route

    /** 법정동 검색 (#226) */
    @Serializable
    data object BjdSearch : WeatherV2Route

    /**
     * 저장한 동의 날씨 미리보기 (#239)
     *
     * @param dongName 읍면동 이름. 화면 제목에 쓴다
     */
    @Serializable
    data class SavedBjdPreview(
        val dongName: String,
        val lat: Double,
        val lng: Double,
    ) : WeatherV2Route

    /**
     * 고른 법정동의 날씨 미리보기. 저장하기 전의 동을 보여 준다 (#228)
     *
     * 도메인 타입(BjdArea)을 통째로 넣지 않고 저장·표시에 쓰는 값만 넣는다
     *
     * @param code 법정동 코드. 저장할 때 쓴다
     * @param doName 시도 이름. 저장할 때 쓴다
     * @param sigunguName 시군구 이름. 저장할 때 쓴다
     * @param dongName 읍면동 이름. 화면 제목과 저장에 쓴다
     */
    @Serializable
    data class AreaPreview(
        val code: String,
        val doName: String,
        val sigunguName: String,
        val dongName: String,
        val lat: Double,
        val lng: Double,
    ) : WeatherV2Route
}

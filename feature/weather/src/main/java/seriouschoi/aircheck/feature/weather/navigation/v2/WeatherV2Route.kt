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

    /** 법정동 검색 (#226) */
    @Serializable
    data object BjdSearch : WeatherV2Route
}

package seriouschoi.aircheck.feature.weather.navigation

import kotlinx.serialization.Serializable

/** 날씨 피처 네비게이션 라우트 */
sealed interface WeatherRoute {
    @Serializable
    data object Main : WeatherRoute

    /** 개발 중인 화면을 바로 보기 위한 라우트 */
    @Serializable
    data object DevMain : WeatherRoute {
        /** 개발용 테스트 위치 (서울시청) */
        const val LAT = 37.5665
        const val LNG = 126.9780
    }

    @Serializable
    data object LocationPicker : WeatherRoute
    
    @Serializable
    data object LocationManage : WeatherRoute
    
    @Serializable
    data object Calendar : WeatherRoute
}

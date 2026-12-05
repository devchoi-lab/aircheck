package seriouschoi.aircheck.feature.weather.navigation

import kotlinx.serialization.Serializable

/** 날씨 피처 네비게이션 라우트 */
sealed interface WeatherRoute {
    @Serializable
    data object Main : WeatherRoute

    /** 새 API 기준의 메인 화면. 옛 [Main]을 지우면 이 이름을 Main으로 바꾼다 */
    @Serializable
    data object MainV2 : WeatherRoute

    @Serializable
    data object LocationPicker : WeatherRoute
    
    @Serializable
    data object LocationManage : WeatherRoute
    
    @Serializable
    data object Calendar : WeatherRoute
}

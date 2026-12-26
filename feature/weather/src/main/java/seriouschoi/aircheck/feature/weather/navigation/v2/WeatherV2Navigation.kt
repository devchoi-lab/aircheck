package seriouschoi.aircheck.feature.weather.navigation.v2

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/** 새 날씨 화면의 네비게이션 그래프 */
fun NavGraphBuilder.weatherV2Graph() {
    // 시작 화면이 검색인 것은 개발 중 확인용이다. 요약 화면을 보려면 Main으로 바꾼다
    navigation<WeatherV2Route.Graph>(startDestination = WeatherV2Route.BjdSearch) {
        composable<WeatherV2Route.Main> {
            WeatherSummaryScreen(
                lat = WeatherV2Route.Main.DEV_LAT,
                lng = WeatherV2Route.Main.DEV_LNG,
                locationName = null,
            )
        }
        composable<WeatherV2Route.BjdSearch> {
            // 고른 법정동의 날씨로 가는 연결은 내비게이션과 페이저(#220)가 정리된 뒤에 한다
            BjdSearchScreen(onAreaSelected = {})
        }
    }
}

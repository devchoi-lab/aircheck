package seriouschoi.aircheck.feature.weather.navigation.v2

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/** 새 날씨 화면의 네비게이션 그래프 */
fun NavGraphBuilder.weatherV2Graph() {
    navigation<WeatherV2Route.Graph>(startDestination = WeatherV2Route.Main) {
        composable<WeatherV2Route.Main> {
            WeatherSummaryScreen(
                lat = WeatherV2Route.Main.DEV_LAT,
                lng = WeatherV2Route.Main.DEV_LNG,
            )
        }
    }
}

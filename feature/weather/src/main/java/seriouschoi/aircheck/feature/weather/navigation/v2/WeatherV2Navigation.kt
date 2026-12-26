package seriouschoi.aircheck.feature.weather.navigation.v2

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import seriouschoi.aircheck.feature.weather.ui.v2.areapreview.AreaPreviewScreen
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/** 새 날씨 화면의 네비게이션 그래프 */
fun NavGraphBuilder.weatherV2Graph(navController: NavController) {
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
            BjdSearchScreen(
                onAreaSelected = { area ->
                    navController.navigate(
                        WeatherV2Route.AreaPreview(
                            code = area.code,
                            name = area.dongName,
                            lat = area.lat,
                            lng = area.lng,
                        ),
                    )
                },
            )
        }
        composable<WeatherV2Route.AreaPreview> { entry ->
            val route: WeatherV2Route.AreaPreview = entry.toRoute()
            AreaPreviewScreen(
                code = route.code,
                name = route.name,
                lat = route.lat,
                lng = route.lng,
                onBack = { navController.popBackStack() },
                // TODO(#228): 저장 뒤 안내와 이동은 저장된 법정동 관리 화면이 생기면 정한다
                onSaved = {},
            )
        }
    }
}

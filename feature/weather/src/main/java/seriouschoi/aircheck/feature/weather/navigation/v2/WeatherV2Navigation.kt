package seriouschoi.aircheck.feature.weather.navigation.v2

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import seriouschoi.aircheck.feature.weather.ui.v2.areapreview.AreaPreviewScreen
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchScreen
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjd.SavedBjdListScreen
import seriouschoi.aircheck.feature.weather.ui.v2.savedbjdpreview.SavedBjdPreviewScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen

/** 새 날씨 화면의 네비게이션 그래프 */
fun NavGraphBuilder.weatherV2Graph(navController: NavController) {
    // 메인 화면이 정해지기 전까지 관리 화면에서 시작한다. 요약 화면을 보려면 Main으로 바꾼다
    navigation<WeatherV2Route.Graph>(startDestination = WeatherV2Route.SavedBjds) {
        composable<WeatherV2Route.Main> {
            WeatherSummaryScreen(
                lat = WeatherV2Route.Main.DEV_LAT,
                lng = WeatherV2Route.Main.DEV_LNG,
                locationName = null,
            )
        }
        composable<WeatherV2Route.SavedBjds> {
            SavedBjdListScreen(
                onBack = { navController.popBackStack() },
                onSearch = { navController.navigate(WeatherV2Route.BjdSearch) },
                onOpen = { item ->
                    navController.navigate(
                        WeatherV2Route.SavedBjdPreview(
                            dongName = item.dongName,
                            lat = item.lat,
                            lng = item.lng,
                        ),
                    )
                },
            )
        }
        composable<WeatherV2Route.SavedBjdPreview> { entry ->
            val route: WeatherV2Route.SavedBjdPreview = entry.toRoute()
            SavedBjdPreviewScreen(
                dongName = route.dongName,
                lat = route.lat,
                lng = route.lng,
                onClose = { navController.popBackStack() },
            )
        }
        composable<WeatherV2Route.BjdSearch> {
            BjdSearchScreen(
                onAreaSelected = { area ->
                    navController.navigate(
                        WeatherV2Route.AreaPreview(
                            code = area.code,
                            doName = area.doName,
                            sigunguName = area.sigunguName,
                            dongName = area.dongName,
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
                doName = route.doName,
                sigunguName = route.sigunguName,
                dongName = route.dongName,
                lat = route.lat,
                lng = route.lng,
                onBack = { navController.popBackStack() },
                // 저장하면 검색·미리보기를 걷어 내고 관리 화면으로 돌아간다. 목록에 방금 저장한 동이 보인다
                onSaved = {
                    navController.popBackStack(route = WeatherV2Route.SavedBjds, inclusive = false)
                },
            )
        }
    }
}

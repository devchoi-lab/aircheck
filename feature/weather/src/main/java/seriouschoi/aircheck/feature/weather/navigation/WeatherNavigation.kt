package seriouschoi.aircheck.feature.weather.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import seriouschoi.aircheck.feature.weather.ui.locationmanage.LocationManageScreen
import seriouschoi.aircheck.feature.weather.ui.locationmanage.LocationManageViewModel
import seriouschoi.aircheck.feature.weather.ui.locationpicker.LocationPickerContract
import seriouschoi.aircheck.feature.weather.ui.locationpicker.LocationPickerScreen
import seriouschoi.aircheck.feature.weather.ui.locationpicker.LocationPickerViewModel
import seriouschoi.aircheck.feature.weather.ui.weather.WeatherScreen
import seriouschoi.aircheck.feature.weather.ui.weather.WeatherViewModel
import seriouschoi.aircheck.feature.weather.ui.calendar.CalendarScreen
import seriouschoi.aircheck.feature.weather.ui.v2.weather.SectionState
import seriouschoi.aircheck.feature.weather.ui.v2.weather.WeatherPage
import seriouschoi.aircheck.feature.weather.ui.v2.weather.WeatherPageSample
import seriouschoi.aircheck.feature.weather.ui.v2.weather.WeatherPageState

/** 날씨 피처 네비게이션 그래프 */
fun NavGraphBuilder.weatherScreen(
    navController: NavController
) {
    composable<WeatherRoute.Main> {
        val viewModel: WeatherViewModel = hiltViewModel()
        val state by viewModel.screenState.collectAsStateWithLifecycle()

        WeatherScreen(
            state = state,
            onIntent = viewModel::processIntent,
            onAddLocation = { navController.navigate(WeatherRoute.LocationManage) },
            onManageLocations = { navController.navigate(WeatherRoute.LocationManage) },
            onCalendarClick = { navController.navigate(WeatherRoute.Calendar) }
        )
    }

    composable<WeatherRoute.MainV2> {
        // 화면 골격 단계: ViewModel 없이 샘플 상태로 그린다. ViewModel이 정해지면 교체한다
        WeatherPage(
            state = WeatherPageState(
                forecast = SectionState.Success(WeatherPageSample.forecast),
                air = SectionState.Success(WeatherPageSample.air),
            ),
        )
    }

    composable<WeatherRoute.LocationPicker> {
        val viewModel: LocationPickerViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(Unit) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is LocationPickerContract.Effect.LocationSaved -> navController.popBackStack()
                }
            }
        }

        LocationPickerScreen(
            uiState = uiState,
            onIntent = viewModel::processIntent,
            onNavigateBack = { navController.popBackStack() }
        )
    }
    
    composable<WeatherRoute.LocationManage> {
        val viewModel: LocationManageViewModel = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LocationManageScreen(
            uiState = uiState,
            onIntent = viewModel::processIntent,
            onNavigateBack = { navController.popBackStack() },
            onAddLocation = { navController.navigate(WeatherRoute.LocationPicker) }
        )
    }
    
    composable<WeatherRoute.Calendar> {
        CalendarScreen(
            onBack = { navController.popBackStack() }
        )
    }
}

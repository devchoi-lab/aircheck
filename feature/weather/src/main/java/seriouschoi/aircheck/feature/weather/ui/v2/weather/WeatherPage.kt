package seriouschoi.aircheck.feature.weather.ui.v2.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.ui.theme.AirCheckPreview
import seriouschoi.aircheck.core.ui.theme.AirCheckPreviewWrapper
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.AirQualityContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.CurrentWeatherContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.DailyForecastContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.ErrorBanner
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.HourlyForecastContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.SectionCard

/**
 * 한 위치([lat], [lng])의 날씨 페이지.
 *
 * 페이지가 컴포지션에 들어오거나 좌표가 바뀔 때 [WeatherPageIntent.Show]를 보낸다.
 */
@Composable
internal fun WeatherPage(lat: Double, lng: Double, modifier: Modifier = Modifier) {
    val viewModel: WeatherPageViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, lat, lng) { viewModel.onIntent(WeatherPageIntent.Show(lat, lng)) }

    WeatherPageContent(state = state, onIntent = viewModel::onIntent, modifier = modifier)
}

/**
 * 날씨 페이지의 내용. 상태를 읽어 그리기만 한다 (ViewModel을 모른다).
 *
 * 섹션 순서: 현재 날씨, 공기질, 시간대별 예보, 일별 예보
 */
@Composable
private fun WeatherPageContent(
    state: WeatherPageState,
    onIntent: (WeatherPageIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        state.error?.let { ErrorBanner(error = it, onIntent = onIntent) }

        SectionCard(title = "현재 날씨", isLoading = state.currentWeather.isLoading) {
            CurrentWeatherContent(state.currentWeather)
        }
        SectionCard(
            title = "공기질",
            isLoading = state.airQuality.isLoading,
            error = state.airQuality.error,
            onIntent = onIntent,
        ) {
            AirQualityContent(state.airQuality)
        }
        SectionCard(title = "시간대별 예보", isLoading = state.forecastByTime.isLoading) {
            HourlyForecastContent(state.forecastByTime)
        }
        SectionCard(title = "일별 예보", isLoading = state.forecastByDaily.isLoading) {
            DailyForecastContent(state.forecastByDaily)
        }
    }
}

// Previews

@AirCheckPreview
@Composable
private fun WeatherPagePreviewSuccess() {
    AirCheckPreviewWrapper {
        WeatherPageContent(state = WeatherPageSample.pageState, onIntent = {})
    }
}

@AirCheckPreview
@Composable
private fun WeatherPagePreviewLoadingFirst() {
    AirCheckPreviewWrapper {
        // 처음 받는 중: 내용이 없어서 "-"로 보인다
        WeatherPageContent(state = WeatherPageState().startLoading(), onIntent = {})
    }
}

@AirCheckPreview
@Composable
private fun WeatherPagePreviewRefreshing() {
    AirCheckPreviewWrapper {
        // 새로고침 중: 받아 둔 내용은 그대로 보이고 로딩 표시만 붙는다
        WeatherPageContent(state = WeatherPageSample.pageState.startLoading(), onIntent = {})
    }
}

@AirCheckPreview
@Composable
private fun WeatherPagePreviewAirFailedAndMidMissing() {
    AirCheckPreviewWrapper {
        val base = WeatherPageSample.pageState
        WeatherPageContent(
            state = base.copy(
                airQuality = base.airQuality.copy(
                    error = WeatherPageError(
                        message = UiText.StringResource(R.string.weather_v2_error_air),
                        confirmIntent = WeatherPageIntent.Refresh,
                    ),
                ),
                forecastByDaily = base.forecastByDaily.copy(
                    items = base.forecastByDaily.items.take(3),
                    notice = UiText.StringResource(R.string.weather_v2_notice_mid_unavailable),
                ),
            ),
            onIntent = {},
        )
    }
}

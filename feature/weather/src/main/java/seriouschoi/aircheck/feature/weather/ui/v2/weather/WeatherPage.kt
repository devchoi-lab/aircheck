package seriouschoi.aircheck.feature.weather.ui.v2.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.ui.theme.AirCheckPreview
import seriouschoi.aircheck.core.ui.theme.AirCheckPreviewWrapper
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.AirQualityContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.CurrentWeatherContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.DailyForecastContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.HourlyForecastContent
import seriouschoi.aircheck.feature.weather.ui.v2.weather.components.SectionCard

/**
 * 한 지역의 날씨 페이지. 상태를 받아 그리기만 한다 (ViewModel을 모른다).
 *
 * 섹션 순서: 현재 날씨, 공기질, 시간대별 예보, 일별 예보
 */
@Composable
internal fun WeatherPage(state: WeatherPageState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        SectionCard(title = "현재 날씨", state = state.forecast) {
            CurrentWeatherContent(it.current)
        }
        SectionCard(title = "공기질", state = state.air) {
            AirQualityContent(it)
        }
        SectionCard(title = "시간대별 예보", state = state.forecast) {
            HourlyForecastContent(it.hourly)
        }
        SectionCard(title = "일별 예보", state = state.forecast) {
            DailyForecastContent(items = it.daily, errors = it.errors)
        }
    }
}

// Previews

@AirCheckPreview
@Composable
private fun WeatherPagePreviewSuccess() {
    AirCheckPreviewWrapper {
        WeatherPage(
            state = WeatherPageState(
                forecast = SectionState.Success(WeatherPageSample.forecast),
                air = SectionState.Success(WeatherPageSample.air),
            ),
        )
    }
}

@AirCheckPreview
@Composable
private fun WeatherPagePreviewLoading() {
    AirCheckPreviewWrapper {
        WeatherPage(state = WeatherPageState())
    }
}

@AirCheckPreview
@Composable
private fun WeatherPagePreviewAirFailedAndMidMissing() {
    AirCheckPreviewWrapper {
        WeatherPage(
            state = WeatherPageState(
                forecast = SectionState.Success(
                    WeatherPageSample.forecast.copy(
                        // 중기예보를 못 가져오면 일별은 3일치만 있고 errors에 담긴다
                        daily = WeatherPageSample.daily.take(3),
                        errors = listOf(
                            ForecastError.MID_LAND_UNAVAILABLE,
                            ForecastError.MID_TA_UNAVAILABLE,
                        ),
                    ),
                ),
                air = SectionState.Failure,
            ),
        )
    }
}

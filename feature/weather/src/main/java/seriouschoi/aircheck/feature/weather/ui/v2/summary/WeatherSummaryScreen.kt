package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.AirSection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.CurrentSection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.DailySection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.ErrorBanner
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.FullScreenError
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.FullScreenLoading
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.HourlySection

/**
 * 한 위치([lat], [lng])의 날씨 요약 화면. (#208)
 *
 * 화면이 보이거나 좌표가 바뀔 때 [WeatherSummaryIntent.Show]를 보낸다.
 */
@Composable
internal fun WeatherSummaryScreen(lat: Double, lng: Double, modifier: Modifier = Modifier) {
    val viewModel: WeatherSummaryViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel, lat, lng) {
        viewModel.onIntent(WeatherSummaryIntent.Show(lat, lng))
    }

    // 앱 전체는 아직 예전 테마(AirCheckTheme)라서 이 화면만 새 테마로 감싼다
    AcTheme {
        WeatherSummaryScreen(state = state, onIntent = viewModel::onIntent, modifier = modifier)
    }
}

/** 상태를 읽어 그리기만 한다. ViewModel을 모른다. */
@Composable
private fun WeatherSummaryScreen(
    state: WeatherSummaryUiState,
    onIntent: (WeatherSummaryIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val onRetry = { onIntent(WeatherSummaryIntent.Refresh) }

    // Surface가 배경색과 그 위 글자색(onBackground)을 같이 정해 준다.
    // Modifier.background만 쓰면 글자·아이콘 기본색이 검정으로 남아 남색 배경에서 안 보인다.
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        when {
            state.content != null -> WeatherSummaryContent(
                locationName = state.locationName ?: UiText.Empty,
                content = state.content,
                isLoading = state.isLoading,
                error = state.error,
                onRetry = onRetry,
            )

            state.error != null -> FullScreenError(state.locationName, state.error, onRetry)
            else -> FullScreenLoading()
        }
    }
}

@Composable
private fun WeatherSummaryContent(
    locationName: UiText,
    content: WeatherSummaryContent,
    isLoading: Boolean,
    error: UiText?,
    onRetry: () -> Unit,
) {
    val insets = WindowInsets.safeDrawing.asPaddingValues()

    // 스크롤한 글자가 상태 바의 시계와 겹치지 않게 위쪽은 상태 바 아래에서 자른다
    Box(
        Modifier
            .fillMaxSize()
            .padding(top = insets.calculateTopPadding()),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = AcTheme.spacing.extraLarge,
                bottom = insets.calculateBottomPadding() + AcTheme.spacing.extraLarge,
            ),
            verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.extraLarge),
        ) {
            if (error != null) item { ErrorBanner(error, onRetry) }
            item { CurrentSection(locationName, content.current) }
            item { HourlySection(content.hourly) }
            item { DailySection(content.daily) }
            item { AirSection(content.air) }
        }
        if (isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

// region Preview

@Preview(name = "정상")
@Composable
private fun WeatherSummaryPreview() = PreviewOf(
    WeatherSummaryUiState(
        locationName = WeatherSummaryPreviewData.locationName,
        content = WeatherSummaryPreviewData.content,
    ),
)

@Preview(name = "처음 불러오는 중")
@Composable
private fun WeatherSummaryFirstLoadingPreview() =
    PreviewOf(WeatherSummaryUiState(isLoading = true))

@Preview(name = "새로고침 중")
@Composable
private fun WeatherSummaryRefreshingPreview() = PreviewOf(
    WeatherSummaryUiState(
        locationName = WeatherSummaryPreviewData.locationName,
        content = WeatherSummaryPreviewData.content,
        isLoading = true,
    ),
)

@Preview(name = "전체 실패")
@Composable
private fun WeatherSummaryErrorPreview() = PreviewOf(
    WeatherSummaryUiState(
        locationName = WeatherSummaryPreviewData.locationName,
        error = UiText.StringResource(R.string.weather_summary_error),
    ),
)

/** 현재 날씨와 공기질을 못 받고 예보만 받은 경우 */
@Preview(name = "일부 실패", heightDp = 2000)
@Composable
private fun WeatherSummaryPartialErrorPreview() = PreviewOf(
    WeatherSummaryUiState(
        locationName = WeatherSummaryPreviewData.locationName,
        content = WeatherSummaryPreviewData.contentWithoutCurrentAndAir,
        error = UiText.StringResource(R.string.weather_summary_partial_error),
    ),
)

/**
 * 글자 크기 설정별 전체 화면. 어르신이 글자를 키워 봐도 깨지지 않는지 확인한다.
 *
 * Preview는 스크롤이 안 돼서 높이를 넉넉히 준다. 200%는 이미지가 커서 렌더러가 못 그리므로
 * dpi를 160(1dp = 1px)으로 낮췄다. 배치는 dp 기준이라 결과는 같다.
 */
@Preview(name = "100%", heightDp = 2000)
@Preview(name = "150%", fontScale = 1.5f, heightDp = 3000)
@Preview(name = "200%", fontScale = 2f, device = "spec:width=411dp,height=3000dp,dpi=160")
@Composable
private fun WeatherSummaryFontScalePreview() = PreviewOf(
    WeatherSummaryUiState(
        locationName = WeatherSummaryPreviewData.locationName,
        content = WeatherSummaryPreviewData.content,
    ),
)

@Composable
private fun PreviewOf(state: WeatherSummaryUiState) {
    AcTheme { WeatherSummaryScreen(state = state, onIntent = {}) }
}

// endregion

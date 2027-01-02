package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.permission.AppPermission
import seriouschoi.aircheck.core.permission.PermissionGate
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.PageHeader
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryIntent
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryView
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.ErrorBanner
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.SummarySkeleton

/**
 * 현재 위치의 날씨 화면 (#269). 권한 → 위치 → 요약 순서로 감싼다.
 *
 * - 위치 권한은 [PermissionGate]가 맡는다. 허용된 뒤에만 위치를 찾는다
 * - 좌표를 얻으면 [WeatherSummaryView]로 날씨를 그린다. 이름은 서버가 좌표로 찾아 준 이름이다
 * - 당기면 위치부터 다시 찾는다 (#310). 찾는 동안·못 찾아도 이전 날씨는 남긴다
 *
 * @param actions 맨 위 줄 오른쪽 버튼. 위치를 찾는 중·실패에도, 요약 화면에도 같이 넘긴다.
 *   권한 안내는 허용할지만 정하는 전체 화면이라 맨 위 줄이 없다 (#270)
 * @param indicator 맨 위 줄 아래 페이저 인디케이터 (#293). [actions]와 같은 곳에 넘긴다.
 *   권한 안내에는 맨 위 줄이 없어서 인디케이터도 없다
 * @param onDecline 권한 안내에서 "직접 위치 고르기"를 누름. 권한 없이 쓸 길이다 (#270)
 */
@Composable
internal fun CurrentLocationWeatherScreen(
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
    indicator: @Composable () -> Unit = {},
    onDecline: (() -> Unit)? = null,
) {
    PermissionGate(
        permission = AppPermission.Location,
        modifier = modifier,
        onDecline = onDecline,
    ) {
        CurrentLocationContent(actions = actions, indicator = indicator)
    }
}

/** 권한을 받은 뒤의 내용. ViewModel을 여기서 만들어서, 권한을 받기 전에는 위치를 찾지 않는다 */
@Composable
private fun CurrentLocationContent(
    actions: @Composable RowScope.() -> Unit,
    indicator: @Composable () -> Unit,
    viewModel: CurrentLocationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // 페이저는 보이는 페이지만 그려서, 페이지에 돌아올 때마다 다시 보낸다 (#306)
    LaunchedEffect(viewModel) { viewModel.onIntent(CurrentLocationIntent.Shown) }

    when (val current = state) {
        is CurrentLocationUiState.Located -> LocatedView(
            state = current,
            onIntent = viewModel::onIntent,
            actions = actions,
            indicator = indicator,
        )

        CurrentLocationUiState.Locating, CurrentLocationUiState.Failed -> LocatingView(
            state = current,
            onRetry = { viewModel.onIntent(CurrentLocationIntent.Retry) },
            actions = actions,
            indicator = indicator,
        )
    }
}

/**
 * 위치를 찾은 뒤의 화면. 요약의 동작을 현재 위치의 동작으로 바꿔 보낸다.
 *
 * 다시 찾다 실패하면 맨 위 줄 위에 배너를 붙인다. 날씨 오류 배너와 따로 둔다.
 * 위치를 못 찾은 것과 날씨를 못 받은 것은 다시 시도할 일이 다르다.
 */
@Composable
private fun LocatedView(
    state: CurrentLocationUiState.Located,
    onIntent: (CurrentLocationIntent) -> Unit,
    actions: @Composable RowScope.() -> Unit,
    indicator: @Composable () -> Unit = {},
) {
    // 위쪽 시스템 바 여백은 배너까지 포함해 여기서 준다. 안쪽 요약은 남은 여백만 쓴다
    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
    ) {
        if (state.relocateFailed) {
            ErrorBanner(
                LocateErrorMessage,
                onRetry = { onIntent(CurrentLocationIntent.Retry) },
                modifier = Modifier.padding(top = AcTheme.spacing.small),
            )
        }
        WeatherSummaryView(
            state = state.weather,
            onIntent = { intent ->
                when (intent) {
                    WeatherSummaryIntent.Refresh -> onIntent(CurrentLocationIntent.Refresh)
                    WeatherSummaryIntent.Retry -> onIntent(CurrentLocationIntent.RetryWeather)
                }
            },
            modifier = Modifier.weight(1f),
            // 위치를 다시 찾는 동안에도 동그라미를 보인다. 날씨를 받을 때까지 이어진다
            refreshing =
                state.relocating || (state.weather.isLoading && state.weather.content != null),
            actions = actions,
            indicator = indicator,
            locationIcon = CurrentLocationIcon,
        )
    }
}

/**
 * 위치를 찾는 중·실패 화면. 요약 화면의 로딩·오류와 같은 모양으로 그린다.
 *
 * 좌표를 얻어 요약 화면으로 바뀔 때 맨 위 줄과 더미 박스가 그대로 이어져 보이게,
 * 요약 화면과 같은 여백·간격과 같은 부품(맨 위 줄, 오류 배너, 더미 박스)을 쓴다.
 * 요약 화면의 바깥 틀이 바뀌면 여기도 같이 바꾼다.
 */
@Composable
private fun LocatingView(
    state: CurrentLocationUiState,
    onRetry: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    indicator: @Composable () -> Unit = {},
) {
    val locating = state == CurrentLocationUiState.Locating
    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = AcTheme.spacing.small),
            verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.extraLarge),
        ) {
            item {
                PageHeader(
                    CurrentLocationName,
                    actions,
                    locationIcon = CurrentLocationIcon,
                    indicator = indicator,
                )
            }
            if (!locating) item { ErrorBanner(LocateErrorMessage, onRetry) }
            item { SummarySkeleton(loading = locating) }
        }
        if (locating) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

private val CurrentLocationName: UiText =
    UiText.StringResource(R.string.label_current_location_name)

// 찾는 중과 찾은 뒤 요약이 같은 아이콘이어야 바뀔 때 이어져 보인다 (#295)
private val CurrentLocationIcon: AcIcon = AcIcon.CurrentLocation

private val LocateErrorMessage: UiText = UiText.StringResource(R.string.current_location_error)

// region Preview

@Preview(name = "위치 찾는 중", showBackground = true)
@Composable
private fun LocatingPreview() = PreviewOf(CurrentLocationUiState.Locating)

@Preview(name = "위치 못 찾음", showBackground = true)
@Composable
private fun FailedPreview() = PreviewOf(CurrentLocationUiState.Failed)

@Preview(name = "다시 찾다 실패", showBackground = true)
@Composable
private fun RelocateFailedPreview() = AcThemePreview {
    LocatedView(
        state = CurrentLocationUiState.Located(
            weather = WeatherSummaryUiState(
                WeatherSummaryPreviewData.content,
                locationName = WeatherSummaryPreviewData.locationName,
            ),
            relocateFailed = true,
        ),
        onIntent = {},
        actions = {},
    )
}

@Composable
private fun PreviewOf(state: CurrentLocationUiState) {
    AcThemePreview { LocatingView(state = state, onRetry = {}, actions = {}) }
}

// endregion

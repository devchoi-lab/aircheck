package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.permission.AppPermission
import seriouschoi.aircheck.core.permission.PermissionGate
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryIntent
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryView

/**
 * 현재 위치의 날씨 화면 (#269). 권한 → 위치 → 요약 순서로 감싼다.
 *
 * - 위치 권한은 [PermissionGate]가 맡는다. 허용된 뒤에만 위치를 찾는다
 * - 위치를 찾는 중·못 찾음·날씨 모두 [WeatherSummaryView] 하나로 그린다 (#310).
 *   이름은 서버가 좌표로 찾아 준 이름이다
 * - 당기면 위치부터 다시 찾는다 (#310). 찾는 동안·못 찾아도 이전 날씨는 남긴다
 *
 * @param actions 맨 위 줄 오른쪽 버튼. 권한 안내는 허용할지만 정하는 전체 화면이라 맨 위 줄이 없다 (#270)
 * @param indicator 맨 위 줄 아래 페이저 인디케이터 (#293). 권한 안내에는 맨 위 줄이 없어서 없다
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

    WeatherSummaryView(
        state = state,
        onIntent = { intent -> viewModel.onIntent(intent.toCurrentLocationIntent()) },
        actions = actions,
        indicator = indicator,
        locationIcon = AcIcon.CurrentLocation,
    )
}

private fun WeatherSummaryIntent.toCurrentLocationIntent(): CurrentLocationIntent = when (this) {
    WeatherSummaryIntent.Refresh -> CurrentLocationIntent.Refresh
    WeatherSummaryIntent.Retry -> CurrentLocationIntent.Retry
}

// region Preview

@Preview(name = "위치 찾는 중")
@Composable
private fun LocatingPreview() = PreviewOf(CurrentLocationState())

@Preview(name = "위치 못 찾음")
@Composable
private fun FailedPreview() = PreviewOf(CurrentLocationState(locating = false, locateFailed = true))

@Preview(name = "다시 찾다 실패")
@Composable
private fun RelocateFailedPreview() = PreviewOf(
    CurrentLocationState(
        weather = WeatherSummaryState(
            location = Coordinate(latitude = 37.5665, longitude = 126.978),
            ui = WeatherSummaryUiState(
                WeatherSummaryPreviewData.content,
                locationName = WeatherSummaryPreviewData.locationName,
            ),
        ),
        locating = false,
        locateFailed = true,
    ),
)

/** ViewModel과 같은 변환을 거쳐서 그린다 */
@Composable
private fun PreviewOf(state: CurrentLocationState) = AcThemePreview {
    WeatherSummaryView(
        state = state.toUiState(),
        onIntent = {},
        locationIcon = AcIcon.CurrentLocation,
    )
}

// endregion

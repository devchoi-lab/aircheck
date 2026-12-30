package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.permission.AppPermission
import seriouschoi.aircheck.core.permission.PermissionGate
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.PageHeader
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.ErrorBanner
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.SummarySkeleton

/**
 * 현재 위치의 날씨 화면 (#269). 권한 → 위치 → 요약 순서로 감싼다.
 *
 * - 위치 권한은 [PermissionGate]가 맡는다. 허용된 뒤에만 위치를 찾는다
 * - 좌표를 얻으면 [WeatherSummaryScreen]을 그린다. 이름은 서버가 좌표로 찾아 준 이름이다
 *
 * @param actions 맨 위 줄 오른쪽 버튼. 권한 안내·위치를 찾는 중·실패·요약 모두에 같은 줄을 그려서
 *   언제나 누를 수 있다. 권한을 거부해도 위치 관리로 갈 수 있게 한다 (#270)
 */
@Composable
internal fun CurrentLocationWeatherScreen(
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    // 앱 전체는 아직 예전 테마(AirCheckTheme)라서 이 화면만 새 테마로 감싼다.
    // 권한 안내 화면도 배경과 글자색을 받게 Surface 안에 둔다
    AcTheme {
        Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            PermissionGate(
                permission = AppPermission.Location,
                header = {
                    // 요약 화면과 같은 자리: 상태 바 아래, 위쪽 여백 small
                    PageHeader(
                        locationName = CurrentLocationName,
                        actions = actions,
                        modifier = Modifier
                            .windowInsetsPadding(TopInsets)
                            .padding(top = AcTheme.spacing.small),
                    )
                },
            ) {
                CurrentLocationContent(actions = actions)
            }
        }
    }
}

/** 권한을 받은 뒤의 내용. ViewModel을 여기서 만들어서, 권한을 받기 전에는 위치를 찾지 않는다 */
@Composable
private fun CurrentLocationContent(actions: @Composable RowScope.() -> Unit) {
    val viewModel: CurrentLocationViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        is CurrentLocationUiState.Located -> WeatherSummaryScreen(
            lat = current.lat,
            lng = current.lng,
            locationName = null,
            actions = actions,
            // 페이저에서 저장한 동의 요약 화면과 같은 ViewModel을 쓰지 않게 (#270)
            viewModelKey = SummaryViewModelKey,
        )
        CurrentLocationUiState.Locating, CurrentLocationUiState.Failed -> LocatingView(
            state = current,
            onRetry = { viewModel.onIntent(CurrentLocationIntent.Retry) },
            actions = actions,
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
            item { PageHeader(CurrentLocationName, actions) }
            if (!locating) item { ErrorBanner(LocateErrorMessage, onRetry) }
            item { SummarySkeleton(loading = locating) }
        }
        if (locating) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

private val CurrentLocationName: UiText =
    UiText.StringResource(R.string.label_current_location_name)
private val LocateErrorMessage: UiText = UiText.StringResource(R.string.current_location_error)
private val TopInsets: WindowInsets
    @Composable get() = WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
private const val SummaryViewModelKey: String = "current-location-summary"

// region Preview

@Preview(name = "위치 찾는 중", showBackground = true)
@Composable
private fun LocatingPreview() = PreviewOf(CurrentLocationUiState.Locating)

@Preview(name = "위치 못 찾음", showBackground = true)
@Composable
private fun FailedPreview() = PreviewOf(CurrentLocationUiState.Failed)

@Composable
private fun PreviewOf(state: CurrentLocationUiState) {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LocatingView(state = state, onRetry = {}, actions = {})
        }
    }
}

// endregion

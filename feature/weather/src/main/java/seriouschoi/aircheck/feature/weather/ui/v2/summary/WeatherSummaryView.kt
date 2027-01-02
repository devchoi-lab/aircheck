package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import seriouschoi.aircheck.core.designsystem.component.AcPullToRefreshBox
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.PageHeader
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.AirSection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.CurrentSection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.DailySection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.ErrorBanner
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.HourlySection
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.SummarySkeleton

/**
 * 한 위치의 날씨 요약. 상태를 받아 그리기만 한다. ViewModel을 모른다 (#208).
 *
 * 새로고침의 뜻이 쓰는 화면마다 달라서(법정동은 날씨만, 현재 위치는 위치부터) 새로고침은
 * 이 화면이 하지 않고 [WeatherSummaryIntent]로 알리기만 한다 (#310).
 *
 * 로딩·오류·내용 모두 같은 [LazyColumn] 하나로 그린다 (#254).
 * 전체 화면 로딩·오류로 바꿔 그리면 맨 위 줄(지역 이름, 바깥 버튼)까지 사라지기 때문이다.
 *
 * - 맨 위 줄은 늘 있다
 * - 오류는 맨 위 줄 아래에 배너로 붙인다. 다시 시도를 누르면 [WeatherSummaryIntent.Retry]
 * - 받은 내용이 없으면 섹션 자리에 더미 박스를 그린다
 * - 당기면 [WeatherSummaryIntent.Refresh] (#309)
 *
 * 불러오는 중 표시는 하나만 보인다. [refreshing]이면 당겨서 새로고침 표시기(동그라미)를 쓰고,
 * 아니면서 불러오는 중이면(처음 불러오기, 전체 실패 뒤 다시 시도) 맨 위 가로 막대를 쓴다.
 * 위치를 찾는 중 화면도 가로 막대라서, 좌표를 찾고 처음 불러올 때까지 막대가 이어져 보인다
 *
 * @param refreshing 동그라미를 보일지. 기본은 받은 날씨가 있는데 다시 받는 중일 때다.
 *   현재 위치는 위치를 다시 찾는 동안에도 켠다
 * @param actions 맨 위 줄 오른쪽에 넣을 버튼 (#254). 이 화면은 버튼이 하는 일을 모른다.
 *   내용과 같이 스크롤되고, 로딩·오류 중에도 보인다. 버튼 한 개 기준으로 자리를 잡는다
 * @param indicator 맨 위 줄 아래에 넣을 페이저 인디케이터 (#293). 이 화면은 페이지를 모른다
 * @param locationIcon 맨 위 줄 이름 왼쪽 아이콘 (#295). 이 화면은 현재 위치인지 모른다
 */
@Composable
internal fun WeatherSummaryView(
    state: WeatherSummaryUiState,
    onIntent: (WeatherSummaryIntent) -> Unit,
    modifier: Modifier = Modifier,
    refreshing: Boolean = state.isLoading && state.content != null,
    actions: @Composable RowScope.() -> Unit = {},
    indicator: @Composable () -> Unit = {},
    locationIcon: AcIcon = AcIcon.Location,
) {
    // 시스템 바 여백은 modifier로 준다. modifier는 바깥(툴바가 있는 화면 등)에서 이미 쓴 여백을 빼고
    // 계산해서, 이 화면을 다른 화면 안에 넣어도 여백이 두 번 들어가지 않는다.
    // 스크롤한 글자가 상태 바의 시계와 겹치지 않게 위쪽은 상태 바 아래에서 자른다
    AcPullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = { onIntent(WeatherSummaryIntent.Refresh) },
        modifier = modifier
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
                    state.locationName,
                    actions,
                    locationIcon = locationIcon,
                    indicator = indicator,
                )
            }
            state.error?.let { error ->
                item { ErrorBanner(error.message(), { onIntent(WeatherSummaryIntent.Retry) }) }
            }
            val content: WeatherSummaryContent? = state.content
            if (content == null) {
                item { SummarySkeleton(loading = state.error == null) }
            } else {
                item { CurrentSection(content.current) }
                item { HourlySection(content.hourly) }
                item { DailySection(content.daily) }
                item { AirSection(content.air) }
            }
            // 아래쪽은 잘라내지 않고 내비게이션 바 뒤로 스크롤되게, 마지막 줄 뒤에 그 높이만큼 비운다.
            // 위의 spacedBy 간격이 이 줄 앞에도 들어가서 끝 여백이 된다
            item { Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.safeDrawing)) }
        }
        if (state.isLoading && !refreshing) LinearProgressIndicator(Modifier.fillMaxWidth())
    }
}

private fun WeatherSummaryUiState.Error.message(): UiText = UiText.StringResource(
    when (this) {
        WeatherSummaryUiState.Error.LOAD_FAILED -> R.string.weather_summary_error
        WeatherSummaryUiState.Error.PARTIAL -> R.string.weather_summary_partial_error
    },
)

// region Preview

@Preview(name = "정상")
@Composable
private fun WeatherSummaryPreview() = PreviewOf(
    WeatherSummaryUiState(WeatherSummaryPreviewData.content, locationName = PREVIEW_NAME),
)

/** 바깥에서 맨 위 줄에 버튼을 넣은 경우 (페이저의 위치 추가 등) */
@Preview(name = "버튼 있음")
@Composable
private fun WeatherSummaryWithActionPreview() = PreviewOf(
    WeatherSummaryUiState(WeatherSummaryPreviewData.content, locationName = PREVIEW_NAME),
    actions = {
        IconButton(onClick = {}) {
            Icon(Icons.Default.Add, stringResource(R.string.content_description_add_location))
        }
    },
)

@Preview(name = "처음 불러오는 중")
@Composable
private fun WeatherSummaryFirstLoadingPreview() =
    PreviewOf(WeatherSummaryUiState(isLoading = true, locationName = PREVIEW_NAME))

@Preview(name = "새로고침 중")
@Composable
private fun WeatherSummaryRefreshingPreview() = PreviewOf(
    WeatherSummaryUiState(
        WeatherSummaryPreviewData.content,
        isLoading = true,
        locationName = PREVIEW_NAME,
    ),
)

@Preview(name = "전체 실패")
@Composable
private fun WeatherSummaryErrorPreview() = PreviewOf(
    WeatherSummaryUiState(
        error = WeatherSummaryUiState.Error.LOAD_FAILED,
        locationName = PREVIEW_NAME,
    ),
)

/** 현재 날씨와 공기질을 못 받고 예보만 받은 경우 */
@Preview(name = "일부 실패", heightDp = 2000)
@Composable
private fun WeatherSummaryPartialErrorPreview() = PreviewOf(
    WeatherSummaryUiState(
        content = WeatherSummaryPreviewData.contentWithoutCurrentAndAir,
        error = WeatherSummaryUiState.Error.PARTIAL,
        locationName = PREVIEW_NAME,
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
    WeatherSummaryUiState(WeatherSummaryPreviewData.content, locationName = PREVIEW_NAME),
)

private val PREVIEW_NAME: UiText = WeatherSummaryPreviewData.locationName

@Composable
private fun PreviewOf(
    state: WeatherSummaryUiState,
    actions: @Composable RowScope.() -> Unit = {},
) {
    AcThemePreview { WeatherSummaryView(state = state, onIntent = {}, actions = actions) }
}

// endregion

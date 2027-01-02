package seriouschoi.aircheck.feature.weather.ui.v2.pager

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.PageHeader
import seriouschoi.aircheck.feature.weather.ui.v2.common.PagerIndicator
import seriouschoi.aircheck.feature.weather.ui.v2.currentlocation.CurrentLocationWeatherScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryScreen
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.ErrorBanner

/**
 * 메인 날씨 화면: 현재 위치와 저장한 동을 좌우로 넘겨 본다 (#270)
 *
 * 페이저는 넘기기만 한다. 페이지 안의 날씨는 페이지마다 요약 화면이 따로 받는다.
 * 페이지마다 맨 위 줄에 + 버튼을 넣는다. 위치 관리로 가는 이유가 대개 위치 추가라서 +로 둔다.
 * 인디케이터도 페이지마다 맨 위 줄 아래에 그린다 (#293). 맨 위 줄이 내용과 같이 스크롤돼서,
 * 페이저 위에 고정해 두면 스크롤한 날씨를 가리기 때문이다
 *
 * @param onOpenLocations + 버튼을 누름. 위치 관리로 간다
 */
@Composable
internal fun WeatherPagerScreen(
    onOpenLocations: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WeatherPagerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    WeatherPager(
        state = state,
        onIntent = viewModel::onIntent,
        onOpenLocations = onOpenLocations,
        modifier = modifier,
    )
}

@Composable
private fun WeatherPager(
    state: WeatherPagerUiState,
    onIntent: (WeatherPagerIntent) -> Unit,
    onOpenLocations: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pages: List<PagerPage> = state.pages
    val pagerState = rememberPagerState { pages.size }
    val actions: @Composable RowScope.() -> Unit = { AddLocationButton(onOpenLocations) }

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
        key = { index -> pages[index].key },
    ) { index ->
        val indicator: @Composable () -> Unit = { PagerIndicator(pages.size, currentPage = index) }
        when (val page = pages[index]) {
            PagerPage.CurrentLocation -> CurrentLocationWeatherScreen(
                actions = actions,
                indicator = indicator,
                // 권한 없이 쓰려면 저장한 동을 봐야 해서 위치 관리로 보낸다
                onDecline = onOpenLocations,
            )

            is PagerPage.Saved -> WeatherSummaryScreen(
                location = LatLng(page.lat, page.lng),
                locationName = page.dongName,
                actions = actions,
                indicator = indicator,
                viewModelKey = page.key,
            )

            PagerPage.LoadFailed -> LoadFailedPage(
                onRetry = { onIntent(WeatherPagerIntent.Retry) },
                actions = actions,
                indicator = indicator,
            )
        }
    }
}

@Composable
private fun AddLocationButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.Default.Add, stringResource(R.string.content_description_add_location))
    }
}

/** 저장 목록을 읽지 못한 페이지. 요약 화면과 같은 자리에 맨 위 줄과 오류 배너를 그린다 */
@Composable
private fun LoadFailedPage(
    onRetry: () -> Unit,
    actions: @Composable RowScope.() -> Unit,
    indicator: @Composable () -> Unit = {},
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top)),
        contentPadding = PaddingValues(top = AcTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.extraLarge),
    ) {
        item { PageHeader(locationName = null, actions = actions, indicator = indicator) }
        item { ErrorBanner(LoadFailedMessage, onRetry) }
    }
}

private val LoadFailedMessage: UiText = UiText.StringResource(R.string.weather_pager_load_failed)

@Preview(name = "저장 목록 못 읽음", showBackground = true)
@Composable
private fun LoadFailedPagePreview() {
    AcThemePreview {
        LoadFailedPage(onRetry = {}, actions = { AddLocationButton(onClick = {}) })
    }
}

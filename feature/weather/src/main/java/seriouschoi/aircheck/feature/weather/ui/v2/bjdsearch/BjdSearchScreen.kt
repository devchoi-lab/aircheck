package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch.BjdSearchUiState.Notice
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.FullScreenError

/**
 * 법정동 검색 화면. (#226)
 *
 * 검색창에 동 이름을 쓰면 맞는 동이 나오고, 고르면 [onAreaSelected]를 부른다.
 */
@Composable
internal fun BjdSearchScreen(onAreaSelected: (BjdArea) -> Unit, modifier: Modifier = Modifier) {
    val viewModel: BjdSearchViewModel = hiltViewModel()
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is BjdSearchEffect.OpenArea -> onAreaSelected(effect.area)
            }
        }
    }

    // 앱 전체는 아직 예전 테마(AirCheckTheme)라서 이 화면만 새 테마로 감싼다
    AcTheme {
        BjdSearchScreen(state, viewModel::onIntent, modifier)
    }
}

/** 상태를 읽어 그리기만 한다. ViewModel을 모른다. */
@Composable
private fun BjdSearchScreen(
    state: BjdSearchUiState,
    onIntent: (BjdSearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        // 키보드가 올라오면 그만큼 목록이 줄어든다 (safeDrawing에 키보드가 들어 있다)
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            SearchField(state.query, onQueryChange = { onIntent(BjdSearchIntent.QueryChanged(it)) })
            // 검색 중에도 이전 목록은 그대로 두고 위에 진행 막대만 얹는다
            Box(Modifier.fillMaxSize()) {
                when (state.notice) {
                    Notice.HINT -> NoticeText(stringResource(R.string.bjd_search_guide))
                    Notice.NOT_FOUND -> NoticeText(stringResource(R.string.bjd_search_not_found))
                    Notice.FAILED -> FullScreenError(
                        message = UiText.StringResource(R.string.bjd_search_error),
                        onRetry = { onIntent(BjdSearchIntent.Retry) },
                    )

                    null -> AreaList(
                        state.items,
                        onItemClick = { onIntent(BjdSearchIntent.AreaClicked(it.code)) },
                    )
                }
                if (state.isLoading) {
                    LinearProgressIndicator(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AcTheme.spacing.screenHorizontal),
                    )
                }
            }
        }
    }
}

/**
 * 처음 들어오면 바로 커서가 가고 키보드가 올라온다. 검색 키를 누르면 키보드만 내린다.
 *
 * 고른 뒤 다른 화면에서 돌아왔을 때(검색어가 있을 때)는 포커스를 주지 않는다.
 * 주면 키보드가 결과를 가리고, 커서가 글자 맨 앞에 간다
 */
@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val isFirstEntry = query.isEmpty()
    LaunchedEffect(focusRequester) { if (isFirstEntry) focusRequester.requestFocus() }

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = AcTheme.spacing.screenHorizontal,
                vertical = AcTheme.spacing.large,
            )
            .focusRequester(focusRequester),
        placeholder = { Text(stringResource(R.string.bjd_search_placeholder)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
    )
}

/** 동 이름을 크게, "시도 시군구"를 그 아래 작게 쓴다. 같은 이름의 동을 아랫줄로 구분한다 */
@Composable
private fun AreaList(items: List<BjdAreaItem>, onItemClick: (BjdAreaItem) -> Unit) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(items, key = { it.code }) { item ->
            ListItem(
                headlineContent = { Text(item.dongName) },
                supportingContent = { Text(item.regionLabel) },
                modifier = Modifier
                    .clickable { onItemClick(item) }
                    .padding(horizontal = AcTheme.spacing.small),
                // 기본 바탕색(surface)은 화면 바탕색과 달라서 줄마다 띠가 생긴다
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            )
        }
    }
}

@Composable
private fun NoticeText(message: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(AcTheme.spacing.screenHorizontal),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

// region Preview

@Preview(name = "입력 전")
@Composable
private fun HintPreview() = PreviewOf(BjdSearchUiState())

@Preview(name = "결과")
@Composable
private fun FoundPreview() = PreviewOf(
    BjdSearchUiState(query = "교동", items = BjdSearchPreviewData.items, notice = null),
)

@Preview(name = "결과를 두고 다시 검색 중")
@Composable
private fun LoadingPreview() = PreviewOf(
    BjdSearchUiState(
        query = "교동1",
        items = BjdSearchPreviewData.items,
        isLoading = true,
        notice = null,
    ),
)

@Preview(name = "결과 없음")
@Composable
private fun NotFoundPreview() = PreviewOf(
    BjdSearchUiState(query = "없는동", notice = Notice.NOT_FOUND),
)

@Preview(name = "실패")
@Composable
private fun FailedPreview() = PreviewOf(BjdSearchUiState(query = "역삼", notice = Notice.FAILED))

@Composable
private fun PreviewOf(state: BjdSearchUiState) = AcThemePreview {
    BjdSearchScreen(state, onIntent = {})
}

// endregion

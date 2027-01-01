package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.components.FullScreenError
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * 저장한 법정동 관리 화면. (#235)
 *
 * - 상단 바에 뒤로가기·편집. 편집 모드에서 동마다 왼쪽 순서 핸들, 오른쪽 삭제 버튼
 * - 핸들을 끌면 화면에서만 옮기고, 놓을 때 한 번 저장한다 (#236)
 * - 목록 맨 아래 "위치 검색". 동을 더할 곳이 여기뿐이라 목록 끝에 둔다
 * - 삭제·순서 저장 실패는 스낵바. 순서는 저장된 순서로 되돌아간다
 *
 * @param onSearch "위치 검색"을 눌렀을 때 부른다
 * @param onOpen 보기 모드에서 동을 눌렀을 때 부른다. 편집 모드에서는 부르지 않는다 (#239)
 */
@Composable
internal fun SavedBjdListScreen(
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onOpen: (SavedBjdItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: SavedBjdListViewModel = hiltViewModel()
    val state: SavedBjdListUiState by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val deleteFailedMessage: String = stringResource(R.string.saved_bjd_delete_failed)
    val reorderFailedMessage: String = stringResource(R.string.saved_bjd_reorder_failed)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                // showSnackbar는 사라질 때까지 멈춘다. 그동안 다음 Effect를 막지 않게 따로 띄운다
                SavedBjdListEffect.DeleteFailed -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(deleteFailedMessage)
                }

                SavedBjdListEffect.ReorderFailed -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(reorderFailedMessage)
                }
            }
        }
    }

    SavedBjdListScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        onSearch = onSearch,
        onOpen = onOpen,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}

/** 상태를 읽어 그리기만 한다. ViewModel을 모른다 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SavedBjdListScreen(
    state: SavedBjdListUiState,
    onIntent: (SavedBjdListIntent) -> Unit,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onOpen: (SavedBjdItem) -> Unit,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.saved_bjd_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.content_description_back),
                        )
                    }
                },
                actions = {
                    val action: TopBarAction = state.topBarAction
                    TextButton(
                        onClick = { onIntent(action.intent) },
                        enabled = state.items.isNotEmpty(),
                    ) {
                        val label: Int = when (action) {
                            TopBarAction.EDIT -> R.string.saved_bjd_edit
                            TopBarAction.DONE -> R.string.saved_bjd_done
                        }
                        Text(stringResource(label))
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .fillMaxSize(),
        ) {
            when (state.status) {
                SavedBjdListUiState.Status.LOADING -> Unit

                SavedBjdListUiState.Status.FAILED -> FullScreenError(
                    message = UiText.StringResource(R.string.saved_bjd_load_failed),
                    onRetry = { onIntent(SavedBjdListIntent.Retry) },
                )

                SavedBjdListUiState.Status.LOADED -> SavedBjdList(
                    items = state.items,
                    mode = state.mode,
                    onIntent = onIntent,
                    onSearch = onSearch,
                    onOpen = onOpen,
                )
            }
        }
    }
}

@Composable
private fun SavedBjdList(
    items: List<SavedBjdItem>,
    mode: SavedBjdListUiState.Mode,
    onIntent: (SavedBjdListIntent) -> Unit,
    onSearch: () -> Unit,
    onOpen: (SavedBjdItem) -> Unit,
) {
    val listState: LazyListState = rememberLazyListState()
    // ReorderableItem으로 감싼 줄끼리만 옮긴다. 안내 문구·검색 버튼 줄은 대상이 아니라 키가 늘 코드다
    val reorderState = rememberReorderableLazyListState(listState) { from, to ->
        onIntent(SavedBjdListIntent.Move(fromCode = from.key as String, toCode = to.key as String))
    }
    LazyColumn(Modifier.fillMaxSize(), state = listState) {
        if (items.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.saved_bjd_empty),
                    modifier = Modifier.padding(
                        horizontal = AcTheme.spacing.screenHorizontal,
                        vertical = AcTheme.spacing.large,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        items(items, key = { it.code }) { item ->
            ReorderableItem(reorderState, key = item.code) { isDragging ->
                val editing: Boolean = mode == SavedBjdListUiState.Mode.EDITING
                ListItem(
                    // 편집 모드에서는 끌기·삭제만. 눌러도 아무 일이 없다 (#239)
                    modifier = Modifier.clickable(enabled = !editing) { onOpen(item) },
                    supportingContent = { Text(item.regionLabel) },
                    leadingContent = if (editing) {
                        {
                            Icon(
                                Icons.Default.DragHandle,
                                contentDescription = stringResource(R.string.saved_bjd_reorder),
                                modifier = Modifier.draggableHandle(
                                    onDragStopped = { onIntent(SavedBjdListIntent.DragEnded) },
                                ),
                            )
                        }
                    } else {
                        null
                    },
                    trailingContent = if (editing) {
                        {
                            IconButton(
                                onClick = { onIntent(SavedBjdListIntent.DeleteClicked(item.code)) },
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.saved_bjd_delete),
                                )
                            }
                        }
                    } else {
                        // 보기 모드에서만 날씨. 못 받았으면 비운다 (#243)
                        item.weather?.let { weather -> { CurrentWeatherBadge(weather) } }
                    },
                    // 끌고 있는 줄이 다른 줄 위에 떠 보이게
                    elevation = ListItemDefaults.elevation(
                        elevation = if (isDragging) 4.dp else 0.dp,
                    ),
                ) {
                    Text(item.dongName)
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AcTheme.spacing.screenHorizontal,
                        vertical = AcTheme.spacing.medium,
                    ),
            ) {
                Icon(Icons.Default.Search, contentDescription = null)
                Spacer(Modifier.width(AcTheme.spacing.small))
                Text(stringResource(R.string.saved_bjd_search))
            }
        }
    }
}

/** 줄 오른쪽의 현재 날씨. 아이콘과 반올림한 기온 (#243) */
@Composable
private fun CurrentWeatherBadge(weather: SavedBjdWeather) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
    ) {
        AcScaledIcon(
            weather.condition.icon.vector,
            contentDescription = stringResource(weather.condition.label),
            size = AcTheme.iconSize.large,
        )
        Text(weather.temperature.asString(), style = MaterialTheme.typography.titleMedium)
    }
}

@Preview
@Composable
private fun SavedBjdListScreenPreview() {
    AcThemePreview {
        SavedBjdListScreen(
            state = SavedBjdListUiState(
                items = SavedBjdListPreviewData.items,
                status = SavedBjdListUiState.Status.LOADED,
            ),
            onIntent = {},
            onBack = {},
            onSearch = {},
            onOpen = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview
@Composable
private fun SavedBjdListScreenEditingPreview() {
    AcThemePreview {
        SavedBjdListScreen(
            state = SavedBjdListUiState(
                items = SavedBjdListPreviewData.items,
                mode = SavedBjdListUiState.Mode.EDITING,
                status = SavedBjdListUiState.Status.LOADED,
            ),
            onIntent = {},
            onBack = {},
            onSearch = {},
            onOpen = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

@Preview
@Composable
private fun SavedBjdListScreenEmptyPreview() {
    AcThemePreview {
        SavedBjdListScreen(
            state = SavedBjdListUiState(status = SavedBjdListUiState.Status.LOADED),
            onIntent = {},
            onBack = {},
            onSearch = {},
            onOpen = {},
            snackbarHostState = remember { SnackbarHostState() },
        )
    }
}

/**
 * 삭제에 실패했을 때 모양. 스낵바는 코루틴에서 띄워야 해서 일반 미리보기에는 안 보이고,
 * 인터랙티브 모드나 Run Preview로 열어야 보인다
 */
@Preview
@Composable
private fun SavedBjdListScreenDeleteFailedPreview() {
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val message: String = stringResource(R.string.saved_bjd_delete_failed)
    LaunchedEffect(snackbarHostState) {
        snackbarHostState.showSnackbar(message)
    }
    AcThemePreview {
        SavedBjdListScreen(
            state = SavedBjdListUiState(
                items = SavedBjdListPreviewData.items,
                mode = SavedBjdListUiState.Mode.EDITING,
                status = SavedBjdListUiState.Status.LOADED,
            ),
            onIntent = {},
            onBack = {},
            onSearch = {},
            onOpen = {},
            snackbarHostState = snackbarHostState,
        )
    }
}

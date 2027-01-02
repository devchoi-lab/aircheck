package seriouschoi.aircheck.core.designsystem.component

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview

/**
 * 당겨서 새로고침. Material [PullToRefreshBox]에 표시기(동그라미) 색만 남색 테마에 맞췄다.
 *
 * 표시기 색은 화면마다 고르지 않게 여기서 정한다. 남색 테마 전체에 해당하는 결정이라서다.
 * 기본 원 색(surfaceContainerHigh)은 남색 배경·카드와 밝기가 거의 같아 잘 안 보인다 (#315).
 * 그래서 화면에서 가장 밝은 강조색 primary로 원을 칠하고, 아이콘은 그 위 글자색 onPrimary로 둔다.
 * primaryContainer는 카드(surfaceContainerHighest)와 밝기가 비슷해서 쓰지 않았다.
 */
@Composable
fun AcPullToRefreshBox(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val state = rememberPullToRefreshState()
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier,
        state = state,
        indicator = {
            PullToRefreshDefaults.Indicator(
                state = state,
                isRefreshing = isRefreshing,
                modifier = Modifier.align(Alignment.TopCenter),
                containerColor = MaterialTheme.colorScheme.primary,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        },
        content = content,
    )
}

/** 새로고침 중이면 표시기가 내려와 있어서 색을 바로 볼 수 있다 */
@Preview
@Composable
private fun AcPullToRefreshBoxPreview() = AcThemePreview {
    AcPullToRefreshBox(
        isRefreshing = true,
        onRefresh = {},
        modifier = Modifier.fillMaxWidth().height(160.dp),
    ) {}
}

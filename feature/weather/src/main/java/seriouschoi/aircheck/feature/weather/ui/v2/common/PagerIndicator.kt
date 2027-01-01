package seriouschoi.aircheck.feature.weather.ui.v2.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R

private val DotSize = 6.dp
private val ArrowSize = 12.dp

/** 강조하지 않은 표시의 투명도. Material의 비활성 내용 투명도와 같다 */
private const val InactiveAlpha = 0.38f

/**
 * 날씨 페이저에서 지금 몇 번째 위치를 보는지 알려 준다 (#293)
 *
 * 첫 자리는 현재 위치라 화살표, 나머지는 점이다. 지금 페이지만 진하게 그린다.
 * 페이지가 하나여도 그린다. 페이지 수와 상관없이 화면 모양이 같게 하려고다.
 * 저장한 동은 최대 10개라 한 줄에 전부 들어가서 줄이거나 넘기지 않는다
 *
 * @param pageCount 전체 페이지 수. 현재 위치 포함
 * @param currentPage 지금 페이지. 0부터
 */
@Composable
internal fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
) {
    val description: String =
        stringResource(R.string.weather_pager_indicator, currentPage + 1, pageCount)
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(pageCount) { index ->
            val color: Color = MaterialTheme.colorScheme.onSurface
                .copy(alpha = if (index == currentPage) 1f else InactiveAlpha)
            if (index == 0) {
                Icon(
                    AcIcon.CurrentLocation.vector,
                    contentDescription = null,
                    modifier = Modifier.size(ArrowSize),
                    tint = color,
                )
            } else {
                Box(Modifier.size(DotSize).background(color, CircleShape))
            }
        }
    }
}

@Preview(name = "현재 위치만")
@Composable
private fun PagerIndicatorSinglePreview() = AcThemePreview {
    PagerIndicator(pageCount = 1, currentPage = 0)
}

@Preview(name = "저장한 동 보는 중")
@Composable
private fun PagerIndicatorSavedPreview() = AcThemePreview {
    PagerIndicator(pageCount = 4, currentPage = 2)
}

@Preview(name = "가득 참 (현재 위치 + 10)")
@Composable
private fun PagerIndicatorFullPreview() = AcThemePreview {
    PagerIndicator(pageCount = 11, currentPage = 0)
}

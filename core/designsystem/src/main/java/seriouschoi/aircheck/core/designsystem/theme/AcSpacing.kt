package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 여백 단계 (디자인 토큰). 화면은 여백에 숫자 대신 이 이름을 쓴다.
 *
 * Material3는 글자·색·모서리만 테마로 주고 여백은 "4dp 단위" 가이드만 있어 직접 정했다.
 * 4dp 배수 다섯 단계. 단계에 없는 값(6, 10, 14…)은 가까운 단계로 맞춘다.
 *
 * 컴포넌트 고유 크기(요일 칸 64dp 등)는 여기 넣지 않고 컴포넌트 코드에 둔다.
 * 여기 넣으면 토큰이 수십 개가 되어 찾기 어렵다.
 * [AcTheme.spacing]으로만 꺼내 쓰도록 생성자를 막아 둔다.
 */
class AcSpacing internal constructor() {
    val extraSmall: Dp = 4.dp
    val small: Dp = 8.dp
    val medium: Dp = 12.dp
    val large: Dp = 16.dp
    val extraLarge: Dp = 24.dp

    /** 화면 좌우 여백 */
    val screenHorizontal: Dp = 24.dp
}

/** 목록은 직접 적는다. 단계를 추가하면 여기에도 넣는다. */
@Preview(name = "여백 단계")
@Composable
private fun AcSpacingPreview() = AcThemePreview {
    val spacing = AcTheme.spacing
    val steps = listOf(
        "extraSmall" to spacing.extraSmall,
        "small" to spacing.small,
        "medium" to spacing.medium,
        "large" to spacing.large,
        "extraLarge" to spacing.extraLarge,
        "screenHorizontal" to spacing.screenHorizontal,
    )
    Column(
        Modifier.padding(AcTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
    ) {
        steps.forEach { (name, size) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "$name ${size.value.toInt()}dp",
                    Modifier.width(SPACING_LABEL_WIDTH),
                    style = MaterialTheme.typography.labelMedium,
                )
                Box(
                    Modifier
                        .width(size)
                        .height(AcTheme.spacing.large)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

private val SPACING_LABEL_WIDTH = 160.dp

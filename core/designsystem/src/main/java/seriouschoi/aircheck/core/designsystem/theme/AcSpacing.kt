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
    val extraSmall: Dp = SpacingStep.ExtraSmall.dp
    val small: Dp = SpacingStep.Small.dp
    val medium: Dp = SpacingStep.Medium.dp
    val large: Dp = SpacingStep.Large.dp
    val extraLarge: Dp = SpacingStep.ExtraLarge.dp

    /** 화면 좌우 여백 */
    val screenHorizontal: Dp = SpacingStep.ScreenHorizontal.dp
}

/** 단계별 값. enum이라 단계를 추가하면 아래 Preview에 자동으로 나온다. */
private enum class SpacingStep(val dp: Dp) {
    ExtraSmall(4.dp),
    Small(8.dp),
    Medium(12.dp),
    Large(16.dp),
    ExtraLarge(24.dp),
    ScreenHorizontal(24.dp),
}

@Preview(name = "여백 단계")
@Composable
private fun AcSpacingPreview() = AcThemePreview {
    Column(
        Modifier.padding(AcTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
    ) {
        SpacingStep.entries.forEach { step ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${step.name} ${step.dp.value.toInt()}dp",
                    Modifier.width(SPACING_LABEL_WIDTH),
                    style = MaterialTheme.typography.labelMedium,
                )
                Box(
                    Modifier
                        .width(step.dp)
                        .height(AcTheme.spacing.large)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
        }
    }
}

private val SPACING_LABEL_WIDTH = 160.dp

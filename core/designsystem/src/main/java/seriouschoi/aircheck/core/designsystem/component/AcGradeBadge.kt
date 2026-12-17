package seriouschoi.aircheck.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import seriouschoi.aircheck.core.designsystem.theme.AcSpacing
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AirGradeColor

enum class AcGradeBadgeSize { Large, Small }

/**
 * 등급 색 배경 위에 등급 이름. 글자를 읽기 전에 색만 봐도 등급이 구별되게 한다.
 *
 * 등급 값(도메인)을 모르게 하려고 글자와 등급 색([AirGradeColor])을 받는다.
 * Large는 상단 메인처럼 단독으로, Small은 목록 줄 끝에 쓴다.
 */
@Composable
fun AcGradeBadge(
    text: String,
    gradeColor: AirGradeColor,
    modifier: Modifier = Modifier,
    size: AcGradeBadgeSize = AcGradeBadgeSize.Small,
) {
    val large = size == AcGradeBadgeSize.Large
    Surface(
        modifier = modifier,
        color = gradeColor.color,
        contentColor = gradeColor.onColor,
        shape = CircleShape,
    ) {
        Text(
            text,
            modifier = Modifier.padding(
                horizontal = if (large) AcSpacing.Large.dp else AcSpacing.Medium.dp,
                vertical = if (large) AcSpacing.Small.dp else AcSpacing.ExtraSmall.dp,
            ),
            style = if (large) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.labelMedium
            },
            fontWeight = FontWeight.Bold,
        )
    }
}

@Preview
@Composable
private fun AcGradeBadgePreview() {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.padding(AcSpacing.Large.dp),
                verticalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
            ) {
                AcGradeBadge("공기 나쁨", AirGradeColor.Bad, size = AcGradeBadgeSize.Large)
                AcGradeBadge("좋음", AirGradeColor.Good)
                AcGradeBadge("나쁨", AirGradeColor.Bad)
                AcGradeBadge("유해", AirGradeColor.Harmful)
                AcGradeBadge("심각", AirGradeColor.Severe)
            }
        }
    }
}

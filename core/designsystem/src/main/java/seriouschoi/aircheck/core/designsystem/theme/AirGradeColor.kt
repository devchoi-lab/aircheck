package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview

/**
 * 대기질 등급 색. Material 색 세트에 없어 따로 둔다.
 *
 * 등급 이름(좋음·나쁨·유해·심각)을 글자로 보여 주지만, 색만 봐도 한눈에 구별되어야 한다.
 * 등급 색 배경 위에 글자를 올리므로 배경색([color])과 글자색([onColor])을 한 쌍으로 둔다.
 * enum이라 등급을 추가하면 아래 Preview에 자동으로 나온다.
 *
 * 임시 색이다. 샘플 화면을 보며 정한다.
 */
enum class AirGradeColor(val color: Color, val onColor: Color) {
    Good(Color(0xFF1E88E5), Color.White),

    /** 노랑은 흰 글자가 안 보여 어두운 글자를 쓴다. */
    Bad(Color(0xFFFBC02D), Color(0xFF212121)),

    Harmful(Color(0xFFF57C00), Color.White),
    Severe(Color(0xFFD32F2F), Color.White),
}

@Preview(name = "대기질 등급 색")
@Composable
private fun AirGradeColorPreview() {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.padding(AcSpacing.Large.dp),
                verticalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
            ) {
                AirGradeColor.entries.forEach { grade ->
                    Surface(
                        Modifier.fillMaxWidth(),
                        color = grade.color,
                        contentColor = grade.onColor,
                    ) {
                        Text(
                            grade.name,
                            Modifier.padding(AcSpacing.Medium.dp),
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                }
            }
        }
    }
}

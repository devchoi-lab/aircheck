package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp

/**
 * Material 글자 단계(MaterialTheme.typography)에 없는 글자 스타일.
 *
 * 제목·본문 등은 Material 단계를 그대로 쓰고, 여기에는 그보다 큰 것만 둔다.
 * 다른 토큰과 같이 enum으로 두고, 아래 Preview에서 Material 단계와 함께 본다.
 */
enum class AcTypography(val style: TextStyle) {
    /** 화면의 대표 숫자 (현재 기온). Material 최대(displayLarge 57sp)보다 크게, 얇게. */
    Hero(TextStyle(fontSize = 88.sp, fontWeight = FontWeight.Light)),
}

/** 앱에서 쓰는 글자 단계 전체. 글자를 키웠을 때 너무 작은 단계가 없는지 본다. */
@Preview(name = "글자 단계 100%", heightDp = 1200)
@Preview(name = "글자 단계 200%", fontScale = 2f, heightDp = 2400)
@Composable
private fun AcTypographyPreview() {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            // Material 글자 단계 15개. Material3 체계에서 고정이라 손으로 적어도 관리할 필요가 없다.
            // 값은 MaterialTheme.typography에서 읽으므로 AcTheme에서 바꾸면 자동으로 따라온다.
            val t = MaterialTheme.typography
            val styles = AcTypography.entries.map { it.name to it.style } + listOf(
                "displayLarge" to t.displayLarge,
                "displayMedium" to t.displayMedium,
                "displaySmall" to t.displaySmall,
                "headlineLarge" to t.headlineLarge,
                "headlineMedium" to t.headlineMedium,
                "headlineSmall" to t.headlineSmall,
                "titleLarge" to t.titleLarge,
                "titleMedium" to t.titleMedium,
                "titleSmall" to t.titleSmall,
                "bodyLarge" to t.bodyLarge,
                "bodyMedium" to t.bodyMedium,
                "bodySmall" to t.bodySmall,
                "labelLarge" to t.labelLarge,
                "labelMedium" to t.labelMedium,
                "labelSmall" to t.labelSmall,
            )
            Column(
                Modifier.padding(AcSpacing.Large.dp),
                verticalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
            ) {
                styles.forEach { (name, style) ->
                    Text("$name ${style.fontSize.value.toInt()}sp 23°", style = style)
                }
            }
        }
    }
}

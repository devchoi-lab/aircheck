package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable

/** Preview의 바탕. 실제 화면과 같은 테마와 배경색을 깐다. */
// 화면에 놓는 부품이 아니라 Preview를 감싸는 틀이라 바깥에서 줄 modifier가 없다
@Suppress("ktlint:compose:modifier-missing-check")
@Composable
fun AcThemePreview(content: @Composable () -> Unit) {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

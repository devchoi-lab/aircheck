package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable

/** Preview의 바탕. 실제 화면과 같은 테마와 배경색을 깐다. */
@Composable
fun AcThemePreview(content: @Composable () -> Unit) {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

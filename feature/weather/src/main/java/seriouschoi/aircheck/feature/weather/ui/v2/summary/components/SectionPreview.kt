package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import seriouschoi.aircheck.core.designsystem.theme.AcTheme

/** 영역 하나만 보는 Preview의 바탕. 화면과 같은 테마와 배경색을 깐다. */
@Composable
internal fun SectionPreview(content: @Composable () -> Unit) {
    AcTheme {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

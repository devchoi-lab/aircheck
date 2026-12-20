package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import kotlin.reflect.KProperty1

/**
 * Material 글자 단계(MaterialTheme.typography)에 없는 글자 스타일.
 *
 * 제목·본문 등은 Material 단계를 그대로 쓰고, 여기에는 그보다 큰 것만 둔다.
 * 아래 Preview에서 Material 단계와 함께 본다.
 * [AcTheme.typography]로만 꺼내 쓰도록 생성자를 막아 둔다.
 */
class AcTypography internal constructor() {
    /** 화면의 대표 숫자 (현재 기온). Material 최대(displayLarge 57sp)보다 크게, 얇게. */
    val hero: TextStyle = TextStyle(fontSize = 88.sp, fontWeight = FontWeight.Light)
}

/** 앱에서 쓰는 글자 단계 전체. 글자를 키웠을 때 너무 작은 단계가 없는지 본다. */
@Preview(name = "글자 단계 100%", heightDp = 1200)
@Preview(name = "글자 단계 200%", fontScale = 2f, heightDp = 2400)
@Composable
private fun AcTypographyPreview() = AcThemePreview {
    Column(
        Modifier.padding(AcTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
    ) {
        AcTypographyItem(AcTypography::hero)

        // Material 글자 단계 15개. 값은 MaterialTheme.typography에서 읽으므로
        // AcTheme에서 바꾸면 자동으로 따라온다.
        MaterialTypographyItem(Typography::displayLarge)
        MaterialTypographyItem(Typography::displayMedium)
        MaterialTypographyItem(Typography::displaySmall)
        MaterialTypographyItem(Typography::headlineLarge)
        MaterialTypographyItem(Typography::headlineMedium)
        MaterialTypographyItem(Typography::headlineSmall)
        MaterialTypographyItem(Typography::titleLarge)
        MaterialTypographyItem(Typography::titleMedium)
        MaterialTypographyItem(Typography::titleSmall)
        MaterialTypographyItem(Typography::bodyLarge)
        MaterialTypographyItem(Typography::bodyMedium)
        MaterialTypographyItem(Typography::bodySmall)
        MaterialTypographyItem(Typography::labelLarge)
        MaterialTypographyItem(Typography::labelMedium)
        MaterialTypographyItem(Typography::labelSmall)
    }
}

/** 이름과 값을 한 번에 얻으려고 속성 자체를 받는다. */
@Composable
private fun AcTypographyItem(property: KProperty1<AcTypography, TextStyle>) =
    TypographyItem(property.name, property.get(AcTheme.typography))

@Composable
private fun MaterialTypographyItem(property: KProperty1<Typography, TextStyle>) =
    TypographyItem(property.name, property.get(MaterialTheme.typography))

@Composable
private fun TypographyItem(name: String, style: TextStyle) {
    Text("$name ${style.fontSize.value.toInt()}sp 23°", style = style)
}

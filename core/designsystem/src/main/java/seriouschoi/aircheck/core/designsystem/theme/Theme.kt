package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 새 디자인 시스템의 테마. Material3 기본 구성에 색만 남색 계열로 바꿨다.
 *
 * - 짙은 남색 배경의 다크 테마 하나만 쓴다. 시스템 라이트·다크 설정을 따르지 않는다.
 *   밝은 배경은 오래 보면 눈이 부셔서 다크로 정했다 (오래 보는 화면 대비).
 *   테마가 하나라 라이트·다크 두 벌을 맞추는 일은 없다.
 * - 메인 색은 남색. 공기질 "좋음"이 맑은 하늘색(파랑)이라, 파랑과 밝기가 크게 다른
 *   남색을 배경으로 써서 겹치지 않게 했다. 날씨·공기질에 따라 색을 바꾸지 않는다
 *   (경우의 수가 너무 많다).
 * - 카드(filled Card가 쓰는 surfaceContainerHighest)는 배경보다 한 단계 밝게 띄운다.
 *
 * Material 기본 보라 톤이 섞이지 않게 surface 계열도 같이 정했다.
 * 기존 core:ui의 AirCheckTheme을 대체할 예정이다.
 */
@Composable
fun AcTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkNavyColors, content = content)
}

private val NavyBackground = Color(0xFF101828)

private val DarkNavyColors = darkColorScheme(
    primary = Color(0xFFA9C1F0),
    onPrimary = Color(0xFF10284F),
    primaryContainer = Color(0xFF26406E),
    onPrimaryContainer = Color(0xFFD8E2F5),
    secondary = Color(0xFFBCC5DC),
    onSecondary = Color(0xFF263045),
    secondaryContainer = Color(0xFF3C465D),
    onSecondaryContainer = Color(0xFFD8E0F5),
    background = NavyBackground,
    onBackground = Color(0xFFE3E6EE),
    surface = NavyBackground,
    onSurface = Color(0xFFE3E6EE),
    surfaceVariant = Color(0xFF2A3447),
    onSurfaceVariant = Color(0xFFA8AFC0),
    surfaceContainerLowest = Color(0xFF0B1220),
    surfaceContainerLow = Color(0xFF141E31),
    surfaceContainer = Color(0xFF18233A),
    surfaceContainerHigh = Color(0xFF1E2A42),
    surfaceContainerHighest = Color(0xFF24304C),
    outline = Color(0xFF8A92A6),
    outlineVariant = Color(0xFF34405A),
)

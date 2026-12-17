package seriouschoi.aircheck.core.designsystem.icon

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.TextUnit

/**
 * 글자 크기 설정을 따라 커지는 아이콘.
 *
 * 날씨 상태·강수확률처럼 글자 대신 뜻을 전하는 아이콘에 쓴다.
 * 글자만 커지고 아이콘이 그대로면 큰 글자로 보는 사람이 정작 날씨를 못 본다.
 * 크기를 sp로 받아 dp로 바꾸므로 비선형 글자 확대(Android 14+)도 그대로 따른다.
 *
 * 꾸미기용·버튼 아이콘은 일반 Icon(dp 고정)을 쓴다.
 * 아이콘은 Material Icon처럼 ImageVector로 받는다. 화면에서는 [AcIcon]의 vector를 넘긴다.
 */
@Composable
fun AcScaledIcon(
    imageVector: ImageVector,
    contentDescription: String?,
    size: TextUnit,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    val sizeDp = with(LocalDensity.current) { size.toDp() }
    Icon(
        imageVector,
        contentDescription = contentDescription,
        modifier = modifier.size(sizeDp),
        tint = tint,
    )
}

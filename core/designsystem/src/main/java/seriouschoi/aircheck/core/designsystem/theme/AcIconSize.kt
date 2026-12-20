package seriouschoi.aircheck.core.designsystem.theme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon

/**
 * 정보성 아이콘 크기 단계. [AcScaledIcon]과 함께 쓴다.
 *
 * sp라 글자 크기 설정을 따라 커진다. 고정 크기 아이콘(dp)은 여기 넣지 않는다.
 * [AcTheme.iconSize]로만 꺼내 쓰도록 생성자를 막아 둔다.
 */
class AcIconSize internal constructor() {
    /** 작은 글자 옆 (일별 강수확률, 시간별 체감) */
    val small: TextUnit = IconSizeStep.Small.sp

    /** 본문·제목 글자 옆 (위치, 상단 체감) */
    val medium: TextUnit = IconSizeStep.Medium.sp

    /** 단독으로 뜻을 전하는 아이콘 (시간별·일별 날씨) */
    val large: TextUnit = IconSizeStep.Large.sp
}

/** 단계별 값. enum이라 단계를 추가하면 아래 Preview에 자동으로 나온다. */
private enum class IconSizeStep(val sp: TextUnit) {
    Small(14.sp),
    Medium(18.sp),
    Large(24.sp),
}

@Preview(name = "아이콘 크기 100%")
@Preview(name = "아이콘 크기 200%", fontScale = 2f)
@Composable
private fun AcIconSizePreview() = AcThemePreview {
    Column(
        Modifier.padding(AcTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
    ) {
        IconSizeStep.entries.forEach { step ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcScaledIcon(AcIcon.Clear.vector, contentDescription = null, size = step.sp)
                Text(
                    "${step.name} ${step.sp.value.toInt()}sp",
                    Modifier.padding(start = AcTheme.spacing.small),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}

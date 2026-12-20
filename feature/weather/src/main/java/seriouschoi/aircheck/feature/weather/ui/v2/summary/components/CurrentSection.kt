package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.component.AcGradeBadge
import seriouschoi.aircheck.core.designsystem.component.AcGradeBadgeSize
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcIconSize
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcSpacing
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.designsystem.theme.AcTypography
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.CurrentState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData

/** 상단 메인 날씨 아이콘. 이미 커서 글자 크기를 따르지 않고 고정한다. */
private val HeroIconSize = 56.dp

/** 상단 메인: 지역, 현재 날씨, 오늘 최고·최저, 공기질 대표 등급 */
@Composable
internal fun CurrentSection(
    locationName: UiText,
    current: CurrentState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AcSpacing.ScreenHorizontal.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AcScaledIcon(
                AcIcon.Location.vector,
                contentDescription = null,
                size = AcIconSize.Medium.sp,
            )
            Spacer(Modifier.width(AcSpacing.ExtraSmall.dp))
            Text(locationName.asString(), style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.size(AcSpacing.Large.dp))
        // 바로 아래에 이름이 글자로 있어 아이콘은 읽지 않는다
        Icon(
            current.condition.icon.vector,
            contentDescription = null,
            modifier = Modifier.size(HeroIconSize),
        )
        Text(
            stringResource(current.condition.label),
            style = MaterialTheme.typography.titleMedium,
        )
        // 화면의 대표 숫자
        Text(current.temperature.asString(), style = AcTypography.Hero.style)
        current.feelsLike?.let { FeelsLikeWithLabel(it) }
        Spacer(Modifier.size(AcSpacing.Small.dp))
        Text(
            stringResource(
                R.string.weather_summary_max_min,
                current.maxTemperature.asString(),
                current.minTemperature.asString(),
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
        current.airGrade?.let {
            Spacer(Modifier.size(AcSpacing.Large.dp))
            AcGradeBadge(
                stringResource(R.string.weather_summary_air_grade, stringResource(it.label)),
                it.color,
                size = AcGradeBadgeSize.Large,
            )
        }
    }
}

/** 상단 메인에서만 아이콘 옆에 "체감" 글자를 붙여 뜻을 익히게 한다. */
@Composable
private fun FeelsLikeWithLabel(value: UiText) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        AcScaledIcon(
            AcIcon.FeelsLike.vector,
            contentDescription = null,
            size = AcIconSize.Medium.sp,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.weather_summary_feels_like, value.asString()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Preview(name = "정상")
@Composable
private fun CurrentSectionPreview() = AcThemePreview {
    val content = WeatherSummaryPreviewData.content
    CurrentSection(content.locationName, content.current)
}

@Preview(name = "값 없음")
@Composable
private fun CurrentSectionEmptyPreview() = AcThemePreview {
    val content = WeatherSummaryPreviewData.contentWithoutCurrentAndAir
    CurrentSection(content.locationName, content.current)
}

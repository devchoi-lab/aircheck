package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.feature.weather.ui.v2.summary.HourlyState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData

/**
 * 시간별 예보. 옆으로 넘겨 본다.
 *
 * 제목 줄은 없다. 칸의 시각("15시", "내일")으로 알아볼 수 있다. TalkBack에는 섹션 이름을 읽힌다 (#221)
 */
@Composable
internal fun HourlySection(hourly: List<HourlyState>, modifier: Modifier = Modifier) {
    val title = stringResource(R.string.weather_summary_hourly_title)
    Column(
        modifier.semantics {
            isTraversalGroup = true
            contentDescription = title
        },
    ) {
        if (hourly.isEmpty()) {
            EmptyNotice(
                stringResource(R.string.weather_summary_hourly_empty),
                Modifier.padding(horizontal = AcTheme.spacing.screenHorizontal),
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = AcTheme.spacing.screenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
        ) {
            items(hourly) { HourlyItem(it) }
        }
    }
}

@Composable
private fun HourlyItem(hour: HourlyState) {
    Card {
        Column(
            modifier = Modifier.padding(AcTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.small),
        ) {
            Text(hour.time.asString(), style = MaterialTheme.typography.labelMedium)
            AcScaledIcon(
                hour.condition.icon.vector,
                contentDescription = stringResource(hour.condition.label),
                size = AcTheme.iconSize.large,
            )
            Text(hour.temperature.asString(), style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcScaledIcon(
                    AcIcon.FeelsLike.vector,
                    contentDescription = stringResource(R.string.label_feels_like),
                    size = AcTheme.iconSize.small,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    hour.feelsLike.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview
@Composable
private fun HourlySectionPreview() = AcThemePreview {
    HourlySection(WeatherSummaryPreviewData.content.hourly)
}

@Preview
@Composable
private fun EmptyPreview() = AcThemePreview {
    HourlySection(
        hourly = emptyList(),
    )
}

package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcIconSize
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcSpacing
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.feature.weather.ui.v2.summary.HourlyState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData

/** 시간별 예보. 옆으로 넘겨 본다. */
@Composable
internal fun HourlySection(hourly: List<HourlyState>, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            stringResource(R.string.weather_summary_hourly_title),
            Modifier.padding(horizontal = AcSpacing.ScreenHorizontal.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.size(AcSpacing.Small.dp))
        if (hourly.isEmpty()) {
            EmptyNotice(
                stringResource(R.string.weather_summary_hourly_empty),
                Modifier.padding(horizontal = AcSpacing.ScreenHorizontal.dp),
            )
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = AcSpacing.ScreenHorizontal.dp),
            horizontalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
        ) {
            items(hourly) { HourlyItem(it) }
        }
    }
}

@Composable
private fun HourlyItem(hour: HourlyState) {
    Card {
        Column(
            modifier = Modifier.padding(AcSpacing.Medium.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AcSpacing.Small.dp),
        ) {
            Text(hour.time.asString(), style = MaterialTheme.typography.labelMedium)
            AcScaledIcon(
                hour.condition.icon.vector,
                contentDescription = stringResource(hour.condition.label),
                size = AcIconSize.Large.sp,
            )
            Text(hour.temperature.asString(), style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AcScaledIcon(
                    AcIcon.FeelsLike.vector,
                    contentDescription = stringResource(R.string.label_feels_like),
                    size = AcIconSize.Small.sp,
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

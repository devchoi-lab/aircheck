package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.component.AcGradeBadge
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.AirItemState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData

/** 공기질 상세. 물질마다 농도와 등급을 한 줄로 보여 준다. */
@Composable
internal fun AirSection(air: List<AirItemState>, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = AcTheme.spacing.screenHorizontal)) {
        Text(
            stringResource(R.string.air_quality_title),
            style = MaterialTheme.typography.titleMedium,
        )
        Spacer(Modifier.size(AcTheme.spacing.small))
        if (air.isEmpty()) {
            EmptyNotice(stringResource(R.string.weather_summary_air_empty))
        }
        air.forEachIndexed { index, item ->
            if (index > 0) HorizontalDivider()
            AirRow(item)
        }
    }
}

@Composable
private fun AirRow(item: AirItemState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = AcTheme.spacing.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            item.name.asString(),
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
        )
        // 글자를 키우면 이름이 측정값까지 차서 붙어 보인다
        Spacer(Modifier.width(AcTheme.spacing.medium))
        Text(
            item.value.asString(),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(AcTheme.spacing.medium))
        if (item.grade != null) {
            AcGradeBadge(stringResource(item.grade.label), item.grade.color)
        } else {
            Text(UiText.Empty.asString())
        }
    }
}

@Preview
@Composable
private fun AirSectionPreview() = AcThemePreview {
    AirSection(WeatherSummaryPreviewData.content.air)
}

@Preview
@Composable
private fun EmptyPreview() = AcThemePreview {
    AirSection(emptyList())
}

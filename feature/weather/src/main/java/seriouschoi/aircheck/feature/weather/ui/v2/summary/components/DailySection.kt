package seriouschoi.aircheck.feature.weather.ui.v2.summary.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.icon.AcScaledIcon
import seriouschoi.aircheck.core.designsystem.theme.AcTheme
import seriouschoi.aircheck.core.designsystem.theme.AcThemePreview
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.summary.DailyState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryPreviewData

/** 글자를 키우면 요일·날짜가 넓어지므로 고정 너비 대신 최소 너비로 쓴다. */
private val DayColumnMinWidth = 64.dp

/**
 * 일별 예보. 세로로 길어 화면 전체와 함께 스크롤된다.
 *
 * 제목 줄은 없다. 요일·날짜로 알아볼 수 있다. TalkBack에는 섹션 이름을 읽힌다 (#221)
 */
@Composable
internal fun DailySection(daily: List<DailyState>, modifier: Modifier = Modifier) {
    val title = stringResource(R.string.weather_summary_daily_title)
    Column(
        modifier = modifier
            .padding(horizontal = AcTheme.spacing.screenHorizontal)
            .semantics {
                isTraversalGroup = true
                contentDescription = title
            },
        verticalArrangement = Arrangement.spacedBy(AcTheme.spacing.extraLarge),
    ) {
        if (daily.isEmpty()) {
            EmptyNotice(stringResource(R.string.weather_summary_daily_empty))
        }
        daily.forEach { DailyRow(it) }
    }
}

@Composable
private fun DailyRow(day: DailyState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.widthIn(min = DayColumnMinWidth)) {
            Text(day.dayOfWeek.asString(), style = MaterialTheme.typography.titleSmall)
            Text(
                day.date.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(AcTheme.spacing.small))
        AcScaledIcon(
            day.condition.icon.vector,
            contentDescription = stringResource(day.condition.label),
            size = AcTheme.iconSize.large,
        )
        Spacer(Modifier.width(AcTheme.spacing.small))
        // 글자를 크게 키워 한 줄에 다 안 들어가면 기온이 다음 줄로 내려간다
        FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
            // 강수확률이 없어도 빈 Row를 둬서 기온이 오른쪽 끝에 붙게 한다
            Row(
                Modifier.align(Alignment.CenterVertically),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                day.precipitationProbability?.let { PrecipitationProbability(it) }
            }
            Temperatures(day.minTemperature, day.maxTemperature)
        }
    }
}

@Composable
private fun Temperatures(min: UiText, max: UiText) {
    Row {
        Text(
            min.asString(),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(" / ", style = MaterialTheme.typography.bodyLarge)
        Text(max.asString(), style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PrecipitationProbability(value: UiText) {
    AcScaledIcon(
        AcIcon.Precipitation.vector,
        contentDescription = stringResource(R.string.label_precipitation_prob),
        size = AcTheme.iconSize.small,
        tint = MaterialTheme.colorScheme.primary,
    )
    Text(
        value.asString(),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

/** 200%에서는 강수확률과 기온이 한 줄에 안 들어가는 날, 기온이 다음 줄로 내려가야 한다. */
@Preview(name = "100%")
@Preview(name = "200%", fontScale = 2f, heightDp = 1500)
@Composable
private fun DailySectionPreview() = AcThemePreview {
    DailySection(WeatherSummaryPreviewData.content.daily)
}

@Preview
@Composable
private fun EmptyPreview() = AcThemePreview {
    DailySection(emptyList())
}

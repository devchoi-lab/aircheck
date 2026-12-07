package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.feature.weather.ui.v2.weather.DailyItemState
import seriouschoi.aircheck.feature.weather.ui.v2.weather.ForecastByDailyState

/** 일별 예보. 3일 이내(단기예보) 뒤에 3일 후(중기예보)가 이어지고, 알릴 것이 있으면 아래에 안내한다. */
@Composable
internal fun DailyForecastContent(state: ForecastByDailyState, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        state.items.forEach { DailyForecastRow(it) }
        state.notice?.let {
            Text(
                text = it.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DailyForecastRow(item: DailyItemState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(item.date.asString(), modifier = Modifier.weight(1f))
        Text("${item.minTemp.asString()} / ${item.maxTemp.asString()}", modifier = Modifier.weight(1.5f))
        Text(
            text = "오전 ${item.amPrecipProb.asString()} / 오후 ${item.pmPrecipProb.asString()}",
            modifier = Modifier.weight(2.5f),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "${item.amWeather.asString()} / ${item.pmWeather.asString()}",
            modifier = Modifier.weight(3f),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

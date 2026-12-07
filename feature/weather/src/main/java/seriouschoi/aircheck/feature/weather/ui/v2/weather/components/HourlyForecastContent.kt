package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.feature.weather.ui.v2.weather.ForecastByTimeState
import seriouschoi.aircheck.feature.weather.ui.v2.weather.HourlyItemState

/** 시간대별 예보 (단기예보). 가로로 넘겨 본다. */
@Composable
internal fun HourlyForecastContent(state: ForecastByTimeState, modifier: Modifier = Modifier) {
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(state.items, key = { it.key }) { HourlyForecastCell(it) }
    }
}

@Composable
private fun HourlyForecastCell(item: HourlyItemState) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(item.time.asString(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(item.temperature.asString())
        Text("체감 ${item.feelsLike.asString()}", style = MaterialTheme.typography.bodySmall)
        Text("강수 ${item.precipitationProbability.asString()}", style = MaterialTheme.typography.bodySmall)
        Text("적설 ${item.snowfall.asString()}", style = MaterialTheme.typography.bodySmall)
        Text(item.sky.asString(), style = MaterialTheme.typography.bodySmall)
        Text(item.precipitationType.asString(), style = MaterialTheme.typography.bodySmall)
    }
}

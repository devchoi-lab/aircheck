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
import seriouschoi.aircheck.core.domain.model.v2.weather.HourlyForecastItem

/** 시간대별 예보 (단기예보). 가로로 넘겨 본다. */
@Composable
internal fun HourlyForecastContent(items: List<HourlyForecastItem>, modifier: Modifier = Modifier) {
    LazyRow(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(items, key = { it.time }) { HourlyForecastCell(it) }
    }
}

@Composable
private fun HourlyForecastCell(item: HourlyForecastItem) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(item.time.toHourText(), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(item.temperature.toTextOrDash("°"))
        Text("체감 ${item.feelsLike.toTextOrDash("°")}", style = MaterialTheme.typography.bodySmall)
        Text("강수 ${item.precipitationProbability.toTextOrDash("%")}", style = MaterialTheme.typography.bodySmall)
        Text("적설 ${item.snowfall.toTextOrDash()}", style = MaterialTheme.typography.bodySmall)
        Text(item.sky.toNameOrDash(), style = MaterialTheme.typography.bodySmall)
        Text(item.precipitationType.toNameOrDash(), style = MaterialTheme.typography.bodySmall)
    }
}

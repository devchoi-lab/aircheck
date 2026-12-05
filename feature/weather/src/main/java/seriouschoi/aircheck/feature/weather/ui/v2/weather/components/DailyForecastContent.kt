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
import seriouschoi.aircheck.core.domain.model.v2.weather.DailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.domain.model.v2.weather.MidDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ShortDailyForecastItem

/**
 * 일별 예보. 3일 이내(단기예보) 뒤에 3일 후(중기예보)가 이어진다.
 * 값이 없는 항목은 "-"로 보여 주고, 중기예보를 못 가져왔으면 안내 문구를 보여 준다.
 */
@Composable
internal fun DailyForecastContent(
    items: List<DailyForecastItem>,
    errors: List<ForecastError>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items.forEach { DailyForecastRow(it) }
        if (errors.isNotEmpty()) {
            Text(
                text = "일부 중기 예보를 불러오지 못했어요",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun DailyForecastRow(item: DailyForecastItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(item.date.toDateText(), modifier = Modifier.weight(1f))
        Text(item.temperatureText(), modifier = Modifier.weight(1.5f))
        Text(
            text = "오전 ${item.amPrecipProb.toTextOrDash("%")} / 오후 ${item.pmPrecipProb.toTextOrDash("%")}",
            modifier = Modifier.weight(2.5f),
            style = MaterialTheme.typography.bodySmall,
        )
        Text(item.weatherText(), modifier = Modifier.weight(3f), style = MaterialTheme.typography.bodySmall)
    }
}

/** 최저/최고 기온. 단기는 소수, 중기는 정수로 오기 때문에 출처 타입별로 만든다. */
private fun DailyForecastItem.temperatureText(): String = when (this) {
    is ShortDailyForecastItem -> "${minTemp.toTextOrDash()} / ${maxTemp.toTextOrDash()}"
    is MidDailyForecastItem -> "${minTemp.toTextOrDash()} / ${maxTemp.toTextOrDash()}"
}

/** 오전/오후 날씨. 단기는 하늘상태와 강수타입, 중기는 문구 분류를 그대로 보여 준다. */
private fun DailyForecastItem.weatherText(): String = when (this) {
    is ShortDailyForecastItem ->
        "${amSky.toNameOrDash()}·${amPrecipitationType.toNameOrDash()} / " +
            "${pmSky.toNameOrDash()}·${pmPrecipitationType.toNameOrDash()}"

    is MidDailyForecastItem -> "${amWeather.toNameOrDash()} / ${pmWeather.toNameOrDash()}"
}

package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.feature.weather.ui.v2.weather.CurrentWeatherState

/** 현재 날씨 (초단기실황) */
@Composable
internal fun CurrentWeatherContent(state: CurrentWeatherState, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabeledValue("기온", state.temperature)
        LabeledValue("체감온도", state.feelsLike)
        LabeledValue("강수량", state.precipitation)
        LabeledValue("습도", state.humidity)
        LabeledValue("풍속", state.windSpeed)
        LabeledValue("풍향", state.windDirection)
        LabeledValue("강수타입", state.precipitationType)
    }
}

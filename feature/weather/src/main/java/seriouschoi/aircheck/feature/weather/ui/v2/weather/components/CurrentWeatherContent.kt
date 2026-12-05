package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeatherInfo

/** 현재 날씨 (초단기실황) */
@Composable
internal fun CurrentWeatherContent(info: CurrentWeatherInfo, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabeledValue("기온", info.temperature.toTextOrDash("°"))
        LabeledValue("체감온도", info.feelsLike.toTextOrDash("°"))
        LabeledValue("강수량", info.precipitation.toTextOrDash("mm"))
        LabeledValue("습도", info.humidity.toTextOrDash("%"))
        LabeledValue("풍속", info.windSpeedMs.toTextOrDash("m/s"))
        LabeledValue("풍향", info.windDirection.toTextOrDash("°"))
        LabeledValue("강수타입", info.precipitationType.toNameOrDash())
    }
}

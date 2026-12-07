package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.feature.weather.ui.v2.weather.AirQualityState
import seriouschoi.aircheck.feature.weather.ui.v2.weather.GasState
import seriouschoi.aircheck.feature.weather.ui.v2.weather.ParticulateState

/** 공기질. 등급은 에어코리아 1시간 등급(1~4)을 그대로 보여 준다. */
@Composable
internal fun AirQualityContent(state: AirQualityState, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabeledValue("측정 시각", state.measuredAt)
        LabeledValue("메인 측정소", state.mainStation)
        ParticulateRow("미세먼지(PM10)", state.pm10)
        ParticulateRow("초미세먼지(PM2.5)", state.pm25)
        GasRow("아황산가스", state.so2)
        GasRow("일산화탄소", state.co)
        GasRow("오존", state.o3)
        GasRow("이산화질소", state.no2)
    }
}

@Composable
private fun ParticulateRow(label: String, state: ParticulateState) {
    LabeledValue(label, state.value)
    LabeledValue("  측정소", state.station)
    LabeledValue("  등급", state.grade)
}

@Composable
private fun GasRow(label: String, state: GasState) {
    LabeledValue(label, state.value)
    LabeledValue("  등급", state.grade)
}

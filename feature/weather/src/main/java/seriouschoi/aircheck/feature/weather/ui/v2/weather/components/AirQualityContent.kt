package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.ParticulateMeasurement

/** 공기질. 등급은 에어코리아 1시간 등급(1~4)을 그대로 보여 준다. */
@Composable
internal fun AirQualityContent(info: AirQualityInfo, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabeledValue("측정 시각", info.measuredAt.toDateTimeText())
        LabeledValue("메인 측정소", info.mainStation)
        LabeledValue("미세먼지(PM10)", info.pm10.toText())
        LabeledValue("초미세먼지(PM2.5)", info.pm25.toText())
        LabeledValue("아황산가스", info.so2.toText())
        LabeledValue("일산화탄소", info.co.toText())
        LabeledValue("오존", info.o3.toText())
        LabeledValue("이산화질소", info.no2.toText())
    }
}

private fun ParticulateMeasurement.toText(): String =
    "${value.toTextOrDash("μg/m³")} · ${station} · 등급 ${grade.toTextOrDash()}"

private fun GasMeasurement.toText(): String =
    "${value.toTextOrDash("ppm")} · 등급 ${grade.toTextOrDash()}"

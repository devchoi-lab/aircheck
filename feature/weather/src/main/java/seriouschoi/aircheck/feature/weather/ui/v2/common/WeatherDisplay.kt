package seriouschoi.aircheck.feature.weather.ui.v2.common

import androidx.annotation.StringRes
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.resource.toTemperatureText
import kotlin.math.roundToInt

/*
 * 날씨를 보여 주는 화면들이 같이 쓰는 표시 규칙. 요약 화면과 저장한 동 목록(#243)이 쓴다.
 * 같은 날씨가 화면마다 다른 아이콘이나 다른 반올림으로 보이지 않게 한곳에 둔다
 */

/** 날씨 상태의 이름과 아이콘. 서버의 WeatherCondition과 짝이다. */
internal enum class ConditionState(@param:StringRes val label: Int, val icon: AcIcon) {
    CLEAR(R.string.weather_condition_clear, AcIcon.Clear),
    MOSTLY_CLOUDY(R.string.weather_condition_mostly_cloudy, AcIcon.MostlyCloudy),
    OVERCAST(R.string.weather_condition_overcast, AcIcon.Overcast),
    SHOWER(R.string.weather_condition_shower, AcIcon.Shower),
    RAIN(R.string.weather_condition_rain, AcIcon.Rain),
    SNOW(R.string.weather_condition_snow, AcIcon.Snow),
    RAIN_SNOW(R.string.weather_condition_rain_snow, AcIcon.RainSnow),

    /** 값이 없거나 모르는 값 */
    UNKNOWN(R.string.weather_condition_unknown, AcIcon.UnknownWeather),
}

internal fun WeatherCondition?.toConditionState(): ConditionState = when (this) {
    WeatherCondition.CLEAR -> ConditionState.CLEAR
    WeatherCondition.MOSTLY_CLOUDY -> ConditionState.MOSTLY_CLOUDY
    WeatherCondition.OVERCAST -> ConditionState.OVERCAST
    WeatherCondition.SHOWER -> ConditionState.SHOWER
    WeatherCondition.RAIN -> ConditionState.RAIN
    WeatherCondition.SNOW -> ConditionState.SNOW
    WeatherCondition.RAIN_SNOW -> ConditionState.RAIN_SNOW
    WeatherCondition.UNKNOWN, null -> ConditionState.UNKNOWN
}

/** 기온은 반올림한 정수로 보여 준다. 시안과 같고, 카드 폭이 일정해진다 */
internal fun Double?.toRoundedTemperatureText(): UiText = this?.roundToInt().toTemperatureText()

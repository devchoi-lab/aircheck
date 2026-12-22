package seriouschoi.aircheck.feature.weather.ui.v2.summary

import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.resource.toDateText
import seriouschoi.aircheck.core.resource.toDayOfWeekText
import seriouschoi.aircheck.core.resource.toHour24Text
import seriouschoi.aircheck.core.resource.toMicrogramPerCubicMeterText
import seriouschoi.aircheck.core.resource.toPercentText
import seriouschoi.aircheck.core.resource.toPpmText
import seriouschoi.aircheck.core.resource.toTemperatureText
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * 임시. 예보 시각과 오늘 날짜를 정할 시간대. 지금은 지원하는 지역이 모두 한국이라 한국 시간으로 고정한다.
 * 서버가 응답에 지역 시간대를 담아 주면 그 값으로 대체하고 지운다
 * (#190, devchoi-lab/aircheck-server#215).
 */
internal val LOCATION_ZONE: ZoneId = ZoneId.of("Asia/Seoul")

/*
 * 도메인 모델(WeatherSummary) → 화면 상태(WeatherSummaryUiState) 변환. (#208)
 *
 * - 기온은 반올림한 정수로 보여 준다. 시안과 같고, 카드 폭이 일정해진다
 * - 오늘은 밖에서 받는다. daily의 첫 날로 정하면, 단기예보를 못 받아 중기만 왔을 때 틀린다
 */

/** 다시 받기 시작할 때. 받아 둔 내용은 남기고 로딩 표시를 켜고 이전 오류를 지운다. */
internal fun WeatherSummaryUiState.startLoading(): WeatherSummaryUiState =
    copy(isLoading = true, error = null)

/**
 * 조회 결과를 반영한다. [today]는 그 지역의 오늘 날짜다.
 *
 * - 보여 줄 것이 있음: 새 내용으로 바꾼다. 못 가져온 것이 있으면 일부 오류를 붙인다
 * - 실패했거나 보여 줄 것이 하나도 없음: 전체 오류. 받아 둔 내용이 있으면 남긴다(새로고침 실패)
 * - 지역 이름: 응답을 받으면 모두 비었어도 바꾼다. 조회에 실패하면 이전 이름을 남긴다
 */
internal fun WeatherSummaryUiState.withResult(
    result: Result<WeatherSummary>,
    today: LocalDate,
): WeatherSummaryUiState {
    val summary = result.getOrNull()
    val locationName = summary?.let { UiText.DynamicString(it.locationName) } ?: this.locationName
    val content = summary?.toContent(today) ?: return copy(
        locationName = locationName,
        isLoading = false,
        error = UiText.StringResource(R.string.weather_summary_error),
    )

    return WeatherSummaryUiState(
        locationName = locationName,
        content = content,
        isLoading = false,
        error = if (summary.errors.isEmpty()) null else {
            UiText.StringResource(R.string.weather_summary_partial_error)
        },
    )
}

/** 보여 줄 것이 하나도 없으면 null. 이때는 전체 오류 화면에 지역 이름만 보여 준다. */
private fun WeatherSummary.toContent(today: LocalDate): WeatherSummaryContent? {
    if (current == null && air == null && hourly.isEmpty() && daily.isEmpty()) return null

    val todayForecast: WeatherSummary.Daily? = daily.find { it.date == today }

    return WeatherSummaryContent(
        current = currentState(current, todayForecast, air?.worst),
        hourly = hourly.map { it.toState() },
        daily = daily.map { it.toState(isToday = it.date == today) },
        air = air?.measurements.orEmpty().map { it.toState() },
    )
}

/** 현재 날씨를 못 받아도 오늘 최고·최저와 공기질 배지는 보여 준다. */
private fun currentState(
    current: WeatherSummary.Current?,
    today: WeatherSummary.Daily?,
    worstAir: AirMeasurement?,
) = CurrentState(
    condition = current?.condition.toState(),
    temperature = current?.temperature.toRoundedTemperatureText(),
    feelsLike = current?.feelsLike?.toRoundedTemperatureText(),
    maxTemperature = today?.maxTemperature.toRoundedTemperatureText(),
    minTemperature = today?.minTemperature.toRoundedTemperatureText(),
    airGrade = worstAir?.grade?.toAirGradeState(),
)

private fun WeatherSummary.Hourly.toState() = HourlyState(
    time = time.toHour24Text(LOCATION_ZONE),
    condition = condition.toState(),
    temperature = temperature.toRoundedTemperatureText(),
    feelsLike = feelsLike.toRoundedTemperatureText(),
)

private fun WeatherSummary.Daily.toState(isToday: Boolean) = DailyState(
    dayOfWeek = if (isToday) UiText.StringResource(R.string.date_today) else date.toDayOfWeekText(),
    date = date.toDateText(),
    condition = condition.toState(),
    precipitationProbability = precipitationProbability?.takeIf { it > 0 }?.toPercentText(),
    minTemperature = minTemperature.toRoundedTemperatureText(),
    maxTemperature = maxTemperature.toRoundedTemperatureText(),
)

private fun AirMeasurement.toState() = AirItemState(
    name = UiText.StringResource(pollutant.nameResId()),
    value = when (pollutant) {
        AirPollutant.PM25, AirPollutant.PM10 -> value?.roundToInt().toMicrogramPerCubicMeterText()
        AirPollutant.O3, AirPollutant.NO2, AirPollutant.SO2, AirPollutant.CO -> value.toPpmText()
    },
    grade = grade?.toAirGradeState(),
)

private fun AirPollutant.nameResId(): Int = when (this) {
    AirPollutant.PM25 -> R.string.air_pollutant_pm25
    AirPollutant.PM10 -> R.string.air_pollutant_pm10
    AirPollutant.O3 -> R.string.air_pollutant_o3
    AirPollutant.NO2 -> R.string.air_pollutant_no2
    AirPollutant.SO2 -> R.string.air_pollutant_so2
    AirPollutant.CO -> R.string.air_pollutant_co
}

private fun WeatherCondition?.toState(): ConditionState = when (this) {
    WeatherCondition.CLEAR -> ConditionState.CLEAR
    WeatherCondition.MOSTLY_CLOUDY -> ConditionState.MOSTLY_CLOUDY
    WeatherCondition.OVERCAST -> ConditionState.OVERCAST
    WeatherCondition.SHOWER -> ConditionState.SHOWER
    WeatherCondition.RAIN -> ConditionState.RAIN
    WeatherCondition.SNOW -> ConditionState.SNOW
    WeatherCondition.RAIN_SNOW -> ConditionState.RAIN_SNOW
    WeatherCondition.UNKNOWN, null -> ConditionState.UNKNOWN
}

/** 에어코리아 1~4등급. 범위는 [AirMeasurement]가 만들 때 확인한다. */
private fun Int.toAirGradeState(): AirGradeState = AirGradeState.entries[this - 1]

private fun Double?.toRoundedTemperatureText(): UiText = this?.roundToInt().toTemperatureText()

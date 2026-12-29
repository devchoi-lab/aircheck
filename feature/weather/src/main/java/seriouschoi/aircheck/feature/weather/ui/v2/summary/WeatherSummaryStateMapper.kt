package seriouschoi.aircheck.feature.weather.ui.v2.summary

import seriouschoi.aircheck.core.domain.model.v2.weather.AirMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.AirPollutant
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.resource.toDateText
import seriouschoi.aircheck.core.resource.toDayOfWeekText
import seriouschoi.aircheck.core.resource.toHour24Text
import seriouschoi.aircheck.core.resource.toMicrogramPerCubicMeterText
import seriouschoi.aircheck.core.resource.toPercentText
import seriouschoi.aircheck.core.resource.toPpmText
import seriouschoi.aircheck.feature.weather.ui.v2.common.toConditionState
import seriouschoi.aircheck.feature.weather.ui.v2.common.toRoundedTemperatureText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/*
 * 도메인 모델(WeatherSummary) → 화면 상태(WeatherSummaryUiState) 변환. (#208)
 *
 * - 날씨 아이콘과 기온 반올림은 목록과 같이 쓰려고 common/WeatherDisplay.kt에 둔다
 * - 오늘은 서버가 준 [WeatherSummary.today]를 쓴다 (#190). 기기 시계는 지역 시간대와 다를 수 있고,
 *   daily의 첫 날로 정하면 단기예보를 못 받아 중기만 왔을 때 틀린다
 * - 시각은 서버가 준 [WeatherSummary.timeZone]으로 표시한다
 */

/**
 * 다시 받기 시작할 때. 받아 둔 내용은 남기고 로딩 표시를 켜고 이전 오류를 지운다.
 *
 * 지역 이름은 로딩 중에도 보이게 여기서 정한다 (#254).
 * [locationName] → 받아 둔 이름(같은 위치 새로고침) → "현재 위치" 순으로 쓴다.
 * 현재 위치는 서버가 이름을 찾아 주기 전까지 이름을 모른다.
 */
internal fun WeatherSummaryUiState.startLoading(locationName: String?): WeatherSummaryUiState =
    copy(
        isLoading = true,
        error = null,
        locationName = locationName?.let { UiText.DynamicString(it) }
            ?: this.locationName
            ?: UiText.StringResource(R.string.label_current_location_name),
    )

/**
 * 조회 결과를 반영한다. 지역 이름은 [locationName]을 쓰고, null이면 서버가 준 이름을 쓴다
 *
 * - 보여 줄 것이 있음: 새 내용으로 바꾼다. 못 가져온 것이 있으면 일부 오류를 붙인다
 * - 실패했거나 보여 줄 것이 하나도 없음: 전체 오류. 받아 둔 내용이 있으면 남긴다(새로고침 실패)
 */
internal fun WeatherSummaryUiState.withResult(
    result: Result<WeatherSummary>,
    locationName: String?,
): WeatherSummaryUiState {
    val summary = result.getOrNull()
    val content = summary?.toContent() ?: return copy(
        isLoading = false,
        error = WeatherSummaryUiState.Error.LOAD_FAILED,
    )

    return WeatherSummaryUiState(
        content = content,
        isLoading = false,
        error = if (summary.errors.isEmpty()) null else WeatherSummaryUiState.Error.PARTIAL,
        locationName = UiText.DynamicString(locationName ?: summary.locationName),
    )
}

/** 보여 줄 것이 하나도 없으면 null. 지역 이름만으로는 화면을 그리지 않는다. */
private fun WeatherSummary.toContent(): WeatherSummaryContent? {
    if (current == null && air == null && hourly.isEmpty() && daily.isEmpty()) return null

    val todayForecast: WeatherSummary.Daily? = daily.find { it.date == today }

    return WeatherSummaryContent(
        current = currentState(current, todayForecast, air?.worst),
        hourly = hourly.map { it.toState(timeZone, today) },
        daily = daily.map { it.toState(isToday = it.date == today) },
        air = air?.measurements.orEmpty().map { it.toState() },
    )
}

/** 현재 날씨를 못 받아도 오늘 최고·최저와 공기질 배지는 보여 준다. */
private fun currentState(
    current: CurrentWeather?,
    today: WeatherSummary.Daily?,
    worstAir: AirMeasurement?,
) = CurrentState(
    condition = current?.condition.toConditionState(),
    temperature = current?.temperature.toRoundedTemperatureText(),
    feelsLike = current?.feelsLike?.toRoundedTemperatureText(),
    maxTemperature = today?.maxTemperature.toRoundedTemperatureText(),
    minTemperature = today?.minTemperature.toRoundedTemperatureText(),
    airGrade = worstAir?.grade?.toAirGradeState(),
)

private fun WeatherSummary.Hourly.toState(zone: ZoneId, today: LocalDate) = HourlyState(
    time = hourLabel(time, zone, today),
    condition = condition.toConditionState(),
    temperature = temperature.toRoundedTemperatureText(),
    feelsLike = feelsLike.toRoundedTemperatureText(),
)

/**
 * 시간별 칸의 시각. "15시"처럼 쓰고, 자정은 날이 바뀐 걸 알게 "내일"·"모레"로 쓴다 (#221)
 *
 * - 시간별 예보는 최대 48시간이라 자정을 두 번 넘을 수 있다
 * - 그보다 뒤의 자정은 오지 않지만, 오면 날짜로 쓴다
 */
private fun hourLabel(time: Instant, zone: ZoneId, today: LocalDate): UiText {
    val local = time.atZone(zone)
    if (local.hour != 0) return local.hour.toHour24Text()
    return when (ChronoUnit.DAYS.between(today, local.toLocalDate())) {
        0L -> local.hour.toHour24Text()
        1L -> UiText.StringResource(R.string.date_tomorrow)
        2L -> UiText.StringResource(R.string.date_day_after_tomorrow)
        else -> local.toLocalDate().toDateText()
    }
}

private fun WeatherSummary.Daily.toState(isToday: Boolean) = DailyState(
    dayOfWeek = if (isToday) UiText.StringResource(R.string.date_today) else date.toDayOfWeekText(),
    date = date.toDateText(),
    condition = condition.toConditionState(),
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

/** 에어코리아 1~4등급. 범위는 [AirMeasurement]가 만들 때 확인한다. */
private fun Int.toAirGradeState(): AirGradeState = AirGradeState.entries[this - 1]


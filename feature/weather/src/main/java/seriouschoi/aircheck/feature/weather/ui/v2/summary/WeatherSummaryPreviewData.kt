package seriouschoi.aircheck.feature.weather.ui.v2.summary

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.resource.toDateText
import seriouschoi.aircheck.core.resource.toDayOfWeekText
import seriouschoi.aircheck.core.resource.toHour24Text
import seriouschoi.aircheck.core.resource.toMicrogramPerCubicMeterText
import seriouschoi.aircheck.core.resource.toPercentText
import seriouschoi.aircheck.core.resource.toPpmText
import seriouschoi.aircheck.core.resource.toTemperatureText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState

/** Preview에만 쓰는 가짜 값. 실제 화면과 테스트에서는 쓰지 않는다. */
internal object WeatherSummaryPreviewData {

    private val zone = ZoneId.of("Asia/Seoul")
    private val firstHour = Instant.parse("2026-12-17T06:00:00Z") // 한국 시간 15시
    private val today = LocalDate.of(2026, 12, 17)

    private val current = CurrentState(
        condition = ConditionState.MOSTLY_CLOUDY,
        temperature = 3.toTemperatureText(),
        feelsLike = (-1).toTemperatureText(),
        maxTemperature = 6.toTemperatureText(),
        minTemperature = (-4).toTemperatureText(),
        airGrade = AirGradeState.HARMFUL,
    )

    private val hourly = listOf(
        hour(0, ConditionState.MOSTLY_CLOUDY, 3, -1),
        hour(1, ConditionState.MOSTLY_CLOUDY, 3, null),
        hour(2, ConditionState.OVERCAST, 2, -2),
        hour(3, ConditionState.RAIN_SNOW, 1, -3),
        hour(4, ConditionState.SNOW, 0, -4),
        hour(5, ConditionState.SNOW, -1, -5),
        hour(6, ConditionState.UNKNOWN, null, null),
        hour(7, ConditionState.CLEAR, -2, -6),
    )

    private val daily = listOf(
        day(0, ConditionState.MOSTLY_CLOUDY, 20, -4, 6),
        day(1, ConditionState.SNOW, 70, -6, 1),
        day(2, ConditionState.CLEAR, null, -8, 0),
        day(3, ConditionState.CLEAR, null, -7, 2),
        day(4, ConditionState.OVERCAST, 30, -3, 4),
        day(5, ConditionState.RAIN, 60, 0, 5),
        day(6, ConditionState.SHOWER, 40, -1, 4),
        day(7, ConditionState.CLEAR, 10, -5, 3),
        day(8, ConditionState.MOSTLY_CLOUDY, 100, -14, -10),
        day(9, ConditionState.UNKNOWN, null, null, null),
    )

    private val air = listOf(
        air(R.string.air_pollutant_pm10, 62.toMicrogramPerCubicMeterText(), AirGradeState.BAD),
        air(R.string.air_pollutant_pm25, 38.toMicrogramPerCubicMeterText(), AirGradeState.HARMFUL),
        air(R.string.air_pollutant_o3, 0.021.toPpmText(), AirGradeState.GOOD),
        air(R.string.air_pollutant_no2, 0.035.toPpmText(), AirGradeState.BAD),
        air(R.string.air_pollutant_co, 0.5.toPpmText(), null),
        air(R.string.air_pollutant_so2, UiText.Empty, null),
    )

    val content = WeatherSummaryContent(
        locationName = UiText.DynamicString("역삼동"),
        current = current,
        hourly = hourly,
        daily = daily,
        air = air,
    )

    val contentWithoutCurrentAndAir = content.copy(
        current = current.copy(
            condition = ConditionState.UNKNOWN,
            temperature = UiText.Empty,
            feelsLike = null,
            airGrade = null,
        ),
        air = emptyList(),
    )

    private fun hour(
        offset: Long,
        condition: ConditionState,
        temperature: Int?,
        feelsLike: Int?,
    ) = HourlyState(
        time = firstHour.plus(offset, ChronoUnit.HOURS).toHour24Text(zone),
        condition = condition,
        temperature = temperature.toTemperatureText(),
        feelsLike = feelsLike.toTemperatureText(),
    )

    private fun day(
        offset: Long,
        condition: ConditionState,
        precipitationProbability: Int?,
        min: Int?,
        max: Int?,
    ) = DailyState(
        dayOfWeek = if (offset == 0L) {
            UiText.StringResource(R.string.date_today)
        } else {
            today.plusDays(offset).toDayOfWeekText()
        },
        date = today.plusDays(offset).toDateText(),
        condition = condition,
        precipitationProbability = precipitationProbability?.toPercentText(),
        minTemperature = min.toTemperatureText(),
        maxTemperature = max.toTemperatureText(),
    )

    private fun air(nameResId: Int, value: UiText, grade: AirGradeState?) = AirItemState(
        name = UiText.StringResource(nameResId),
        value = value,
        grade = grade,
    )
}

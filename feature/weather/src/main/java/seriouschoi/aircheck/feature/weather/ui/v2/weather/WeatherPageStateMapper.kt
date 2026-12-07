package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeatherInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.DailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.HourlyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.MidDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ParticulateMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.ShortDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherForecast
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.resource.toAngleText
import seriouschoi.aircheck.core.resource.toDecimalText
import seriouschoi.aircheck.core.resource.toMicrogramPerCubicMeterText
import seriouschoi.aircheck.core.resource.toMillimeterText
import seriouschoi.aircheck.core.resource.toPercentText
import seriouschoi.aircheck.core.resource.toPpmText
import seriouschoi.aircheck.core.resource.toSpeedText
import seriouschoi.aircheck.core.resource.toTemperatureText
import seriouschoi.aircheck.core.resource.toDateText
import seriouschoi.aircheck.core.resource.toDateTimeText
import seriouschoi.aircheck.core.resource.toHourText
import java.time.ZoneId

/**
 * 임시. 예보와 측정 시각을 보여 줄 시간대. 예보는 그 지역의 시간으로 보여 주는데,
 * 지금은 지원하는 지역이 모두 한국이라 한국 시간으로 고정한다.
 * 서버가 응답에 지역 시간대를 담아 주면 그 값으로 대체하고 지운다 (#190).
 */
private val LOCATION_ZONE: ZoneId = ZoneId.of("Asia/Seoul")

/*
 * 도메인 모델 → 화면 상태(WeatherPageState) 변환.
 *
 * 도메인이 바뀌면 이 파일만 고치면 되고, 화면 상태와 Page는 영향을 받지 않는다.
 * 새로 받은 결과는 기존 상태 위에 덮어쓴다. 실패하면 이미 받은 내용은 그대로 두고 오류만 붙인다.
 */

/** 다시 받기 시작할 때. 이미 있는 내용은 그대로 두고 로딩 표시를 켜고 이전 오류를 지운다. */
internal fun WeatherPageState.startLoading(): WeatherPageState = copy(
    currentWeather = currentWeather.copy(isLoading = true),
    airQuality = airQuality.copy(isLoading = true, error = null),
    forecastByTime = forecastByTime.copy(isLoading = true),
    forecastByDaily = forecastByDaily.copy(isLoading = true),
    error = null,
)

/** 예보 조회 결과를 반영한다. 공기질 섹션은 건드리지 않는다. */
internal fun WeatherPageState.withForecastResult(result: Result<WeatherForecast>): WeatherPageState =
    result.fold(onSuccess = { withForecast(it) }, onFailure = { failedForecast() })

/** 공기질 조회 결과를 반영한다. 예보 섹션과 페이지 오류는 건드리지 않는다. */
internal fun WeatherPageState.withAirResult(result: Result<AirQualityInfo>): WeatherPageState =
    result.fold(onSuccess = { withAir(it) }, onFailure = { failedAir() })

internal fun WeatherPageState.withForecast(forecast: WeatherForecast): WeatherPageState = copy(
    currentWeather = forecast.current.toState(),
    forecastByTime = ForecastByTimeState(items = forecast.hourly.map { it.toState() }),
    forecastByDaily = ForecastByDailyState(
        items = forecast.daily.map { it.toState() },
        notice = forecast.errors.takeIf { it.isNotEmpty() }
            ?.let { UiText.StringResource(R.string.weather_v2_notice_mid_unavailable) },
    ),
)

internal fun WeatherPageState.withAir(air: AirQualityInfo): WeatherPageState = copy(airQuality = air.toState())

/** 예보 실패는 현재 날씨, 시간별, 일별이 모두 걸려 있어서 페이지 오류로 알린다. 받아 둔 내용은 남긴다. */
private fun WeatherPageState.failedForecast(): WeatherPageState = copy(
    currentWeather = currentWeather.copy(isLoading = false),
    forecastByTime = forecastByTime.copy(isLoading = false),
    forecastByDaily = forecastByDaily.copy(isLoading = false),
    error = pageError(R.string.weather_v2_error_forecast),
)

/** 공기질 실패는 그 섹션만 알린다. */
private fun WeatherPageState.failedAir(): WeatherPageState = copy(
    airQuality = airQuality.copy(isLoading = false, error = pageError(R.string.weather_v2_error_air)),
)

private fun pageError(messageResId: Int) = WeatherPageError(
    message = UiText.StringResource(messageResId),
    confirmIntent = WeatherPageIntent.Refresh,
)

private fun CurrentWeatherInfo.toState() = CurrentWeatherState(
    temperature = temperature.toTemperatureText(),
    feelsLike = feelsLike.toTemperatureText(),
    precipitation = precipitation.toMillimeterText(),
    humidity = humidity.toPercentText(),
    windSpeed = windSpeedMs.toSpeedText(),
    windDirection = windDirection.toAngleText(),
    precipitationType = precipitationType.toNameText(),
)

private fun HourlyForecastItem.toState() = HourlyItemState(
    key = time.epochSecond,
    time = time.toHourText(LOCATION_ZONE),
    temperature = temperature.toTemperatureText(),
    feelsLike = feelsLike.toTemperatureText(),
    precipitationProbability = precipitationProbability.toPercentText(),
    snowfall = snowfall.toDecimalText(),
    sky = sky.toNameText(),
    precipitationType = precipitationType.toNameText(),
)

/** 단기는 기온이 소수, 날씨가 하늘상태와 강수타입이고, 중기는 기온이 정수, 날씨가 문구 분류라서 출처별로 만든다. */
private fun DailyForecastItem.toState(): DailyItemState = when (this) {
    is ShortDailyForecastItem -> DailyItemState(
        key = date.toEpochDay(),
        date = date.toDateText(),
        minTemp = minTemp.toTemperatureText(),
        maxTemp = maxTemp.toTemperatureText(),
        amPrecipProb = amPrecipProb.toPercentText(),
        pmPrecipProb = pmPrecipProb.toPercentText(),
        amWeather = skyAndPrecipitation(amSky, amPrecipitationType),
        pmWeather = skyAndPrecipitation(pmSky, pmPrecipitationType),
    )

    is MidDailyForecastItem -> DailyItemState(
        key = date.toEpochDay(),
        date = date.toDateText(),
        minTemp = minTemp.toTemperatureText(),
        maxTemp = maxTemp.toTemperatureText(),
        amPrecipProb = amPrecipProb.toPercentText(),
        pmPrecipProb = pmPrecipProb.toPercentText(),
        amWeather = amWeather.toNameText(),
        pmWeather = pmWeather.toNameText(),
    )
}

private fun skyAndPrecipitation(sky: Any?, precipitationType: Any?): UiText =
    UiText.DynamicString("${sky ?: "-"} (${precipitationType ?: "-"})")

private fun AirQualityInfo.toState() = AirQualityState(
    measuredAt = measuredAt.toDateTimeText(LOCATION_ZONE),
    mainStation = UiText.DynamicString(mainStation),
    pm10 = pm10.toState(),
    pm25 = pm25.toState(),
    so2 = so2.toState(),
    co = co.toState(),
    o3 = o3.toState(),
    no2 = no2.toState(),
)

private fun ParticulateMeasurement.toState() = ParticulateState(
    value = value.toMicrogramPerCubicMeterText(),
    station = UiText.DynamicString(station),
    grade = grade.toGradeText(),
)

private fun GasMeasurement.toState() = GasState(
    value = value.toPpmText(),
    grade = grade.toGradeText(),
)

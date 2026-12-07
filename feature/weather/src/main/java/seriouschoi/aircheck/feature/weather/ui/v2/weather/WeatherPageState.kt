package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.resource.UiText

/**
 * 한 위치 날씨 페이지의 상태. 도메인 모델이 아니라 **화면 구조**대로 정의한다.
 *
 * 값은 화면에 그대로 보여 줄 [UiText]로 들고, 없으면 [UiText.Empty]("-")다.
 * 그래서 로딩 중이거나 실패해도 이미 받은 내용은 그대로 남고, 화면은 읽어서 그리기만 한다.
 */
internal data class WeatherPageState(
    /** 이 상태의 내용이 어느 위치의 것인지. 아직 보여 줄 위치를 받지 않았으면 null */
    val location: Coordinate? = null,
    val currentWeather: CurrentWeatherState = CurrentWeatherState(),
    val airQuality: AirQualityState = AirQualityState(),
    val forecastByTime: ForecastByTimeState = ForecastByTimeState(),
    val forecastByDaily: ForecastByDailyState = ForecastByDailyState(),
    /** 페이지 전체에 해당하는 실패 (예보를 못 받음) */
    val error: WeatherPageError? = null,
)

/** 현재 날씨 */
internal data class CurrentWeatherState(
    val temperature: UiText = UiText.Empty,
    val feelsLike: UiText = UiText.Empty,
    val precipitation: UiText = UiText.Empty,
    val humidity: UiText = UiText.Empty,
    val windSpeed: UiText = UiText.Empty,
    val windDirection: UiText = UiText.Empty,
    val precipitationType: UiText = UiText.Empty,
    val isLoading: Boolean = false,
)

/** 공기질. 한 섹션만 실패할 수 있어서 [error]를 따로 갖는다. */
internal data class AirQualityState(
    val measuredAt: UiText = UiText.Empty,
    val mainStation: UiText = UiText.Empty,
    val pm10: ParticulateState = ParticulateState(),
    val pm25: ParticulateState = ParticulateState(),
    val so2: GasState = GasState(),
    val co: GasState = GasState(),
    val o3: GasState = GasState(),
    val no2: GasState = GasState(),
    val isLoading: Boolean = false,
    val error: WeatherPageError? = null,
)

internal data class ParticulateState(
    val value: UiText = UiText.Empty,
    val station: UiText = UiText.Empty,
    val grade: UiText = UiText.Empty,
)

internal data class GasState(
    val value: UiText = UiText.Empty,
    val grade: UiText = UiText.Empty,
)

/** 시간대별 예보 */
internal data class ForecastByTimeState(
    val items: List<HourlyItemState> = emptyList(),
    val isLoading: Boolean = false,
)

internal data class HourlyItemState(
    /** 목록에서 항목을 구별하는 값 (예보 시각의 epoch second) */
    val key: Long,
    val time: UiText,
    val temperature: UiText,
    val feelsLike: UiText,
    val precipitationProbability: UiText,
    val snowfall: UiText,
    val sky: UiText,
    val precipitationType: UiText,
)

/** 일별 예보 */
internal data class ForecastByDailyState(
    val items: List<DailyItemState> = emptyList(),
    /** 오류는 아니지만 알려 줄 것 (예: 중기예보 일부를 못 받음). 다시 시도할 동작이 없다. */
    val notice: UiText? = null,
    val isLoading: Boolean = false,
)

internal data class DailyItemState(
    /** 목록에서 항목을 구별하는 값 (날짜의 epoch day) */
    val key: Long,
    val date: UiText,
    val minTemp: UiText,
    val maxTemp: UiText,
    val amPrecipProb: UiText,
    val pmPrecipProb: UiText,
    val amWeather: UiText,
    val pmWeather: UiText,
)

/** 화면이 사용자에게 보여 주는 실패. 확인하면 [confirmIntent]를 실행한다. */
internal data class WeatherPageError(
    val message: UiText,
    val confirmIntent: WeatherPageIntent,
)

/** 페이지에서 일어나는 사용자 동작 */
internal sealed interface WeatherPageIntent {
    /** 이 위치의 날씨를 보여 주기. 페이지가 보일 때 보낸다 */
    data class Show(val lat: Double, val lng: Double) : WeatherPageIntent

    /** 다시 받기 (새로고침, 실패 후 재시도) */
    data object Refresh : WeatherPageIntent
}

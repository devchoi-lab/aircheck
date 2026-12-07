package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandWeatherType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.SkyCondition
import seriouschoi.aircheck.core.domain.model.v2.weather.AirQualityInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeatherInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.DailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.HourlyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.MidDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ParticulateMeasurement
import seriouschoi.aircheck.core.domain.model.v2.weather.ShortDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherForecast
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** 프리뷰와 화면 골격 확인용 샘플 데이터. 실제 데이터는 ViewModel이 채운다. */
internal object WeatherPageSample {

    private val baseTime = Instant.parse("2026-12-04T03:00:00Z")
    private val today = LocalDate.of(2026, 12, 4)

    val current = CurrentWeatherInfo(
        temperature = 21.3,
        feelsLike = 20.1,
        precipitation = 0.0,
        humidity = 45,
        windSpeedMs = 2.4,
        windDirection = 158,
        precipitationType = PrecipitationType.NONE,
    )

    val hourly: List<HourlyForecastItem> = (0 until 8).map { hour ->
        HourlyForecastItem(
            time = baseTime.plus(hour.toLong(), ChronoUnit.HOURS),
            temperature = 18.0 + hour,
            feelsLike = 17.0 + hour,
            precipitationProbability = 10 * hour,
            snowfall = null,
            sky = SkyCondition.MOSTLY_CLOUDY,
            precipitationType = PrecipitationType.NONE,
        )
    }

    val daily: List<DailyForecastItem> =
        (0 until 3).map { day ->
            ShortDailyForecastItem(
                date = today.plusDays(day.toLong()),
                minTemp = 8.0 + day,
                maxTemp = 19.0 + day,
                amPrecipProb = 10,
                pmPrecipProb = 30,
                amSky = SkyCondition.CLEAR,
                pmSky = SkyCondition.OVERCAST,
                amPrecipitationType = PrecipitationType.NONE,
                pmPrecipitationType = PrecipitationType.RAIN,
            )
        } + (3 until 8).map { day ->
            MidDailyForecastItem(
                date = today.plusDays(day.toLong()),
                minTemp = 5,
                maxTemp = 14,
                amPrecipProb = 20,
                pmPrecipProb = 20,
                amWeather = MidLandWeatherType.MOSTLY_CLOUDY,
                pmWeather = MidLandWeatherType.OVERCAST_RAIN,
            )
        }

    val forecast = WeatherForecast(
        current = current,
        hourly = hourly,
        daily = daily,
        errors = emptyList(),
    )

    val air = AirQualityInfo(
        measuredAt = baseTime,
        mainStation = "중구",
        pm10 = ParticulateMeasurement(value = 45, station = "중구", grade = 2),
        pm25 = ParticulateMeasurement(value = 23, station = "소사본동", grade = 2),
        so2 = GasMeasurement(value = 0.003, grade = 1),
        co = GasMeasurement(value = 0.4, grade = 1),
        o3 = GasMeasurement(value = 0.045, grade = 1),
        no2 = GasMeasurement(value = null, grade = null),
    )

    /** 샘플 도메인 데이터를 화면 상태로 바꾼 것 */
    val pageState: WeatherPageState = WeatherPageState().withForecast(forecast).withAir(air)
}

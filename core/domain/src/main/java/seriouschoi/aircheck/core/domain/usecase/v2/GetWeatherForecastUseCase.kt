package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidTaForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.ShortForecast
import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeatherInfo
import seriouschoi.aircheck.core.domain.model.v2.weather.DailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.domain.model.v2.weather.HourlyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.MidDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ShortDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherForecast
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
import java.time.LocalDate
import javax.inject.Inject

/** 단기예보를 가져오지 못해 현재 날씨, 시간별, 3일 이내 일별을 만들 수 없을 때 */
class ShortForecastMissingException : IllegalStateException("단기예보가 없다")

/**
 * 한 지역의 날씨 예보 조회 UseCase.
 *
 * - 단기예보가 없으면 실패한다 (현재 날씨, 시간별, 3일 이내 일별이 모두 단기예보에서 온다)
 * - 중기예보(육상, 기온)는 일부 또는 전부 없어도 성공으로 돌려주고, 못 가져온 것을 [WeatherForecast.errors]에 담는다
 * - 일별은 단기(3일 이내) 뒤에 중기(3일 후)를 날짜순으로 잇는다. 같은 날짜는 단기를 우선한다
 * - 시간별은 시간순으로 정렬해서 돌려준다
 */
class GetWeatherForecastUseCase @Inject constructor(
    private val repository: ForecastRepository,
) {
    suspend operator fun invoke(lat: Double, lng: Double): Result<WeatherForecast> {
        val kma = repository.fetch(lat, lng).getOrElse { return Result.failure(it) }
        // 의도한 실패는 이것뿐이다. 변환 중 생기는 코드 버그는 Result에 담지 않고 그대로 던진다
        val short = kma.shortForecast ?: return Result.failure(ShortForecastMissingException())
        return Result.success(kma.toWeatherForecast(short))
    }
}

private fun KmaWeather.toWeatherForecast(short: ShortForecast): WeatherForecast {
    val errors = buildList {
        if (midLandForecast == null) add(ForecastError.MID_LAND_UNAVAILABLE)
        if (midTaForecast == null) add(ForecastError.MID_TA_UNAVAILABLE)
    }

    val shortDaily = short.toShortDaily()
    val shortDates = shortDaily.map { it.date }.toSet()
    val midDaily = toMidDaily().filter { it.date !in shortDates }

    return WeatherForecast(
        current = short.current.let {
            CurrentWeatherInfo(
                temperature = it.temperature,
                feelsLike = it.feelsLike,
                precipitation = it.precipitation,
                humidity = it.humidity,
                windSpeedMs = it.windSpeedMs,
                windDirection = it.windDirection,
                precipitationType = it.precipitationType,
            )
        },
        hourly = short.hourlyForecast.sortedBy { it.time }.map {
            HourlyForecastItem(
                time = it.time,
                temperature = it.temperature,
                feelsLike = it.feelsLike,
                precipitationProbability = it.precipitationProbability,
                snowfall = it.snowfall,
                sky = it.sky,
                precipitationType = it.precipitationType,
            )
        },
        daily = shortDaily + midDaily,
        errors = errors,
    )
}

private fun ShortForecast.toShortDaily(): List<DailyForecastItem> =
    dailyForecast.sortedBy { it.date }.map {
        ShortDailyForecastItem(
            date = it.date,
            minTemp = it.minTemp,
            maxTemp = it.maxTemp,
            amPrecipProb = it.amPrecipProb,
            pmPrecipProb = it.pmPrecipProb,
            amSky = it.amSky,
            pmSky = it.pmSky,
            amPrecipitationType = it.amPrecipitationType,
            pmPrecipitationType = it.pmPrecipitationType,
        )
    }

/** 중기육상예보(날씨, 강수확률)와 중기기온예보(기온)를 날짜로 맞춘다. 한쪽에만 있는 날짜는 없는 값을 null로 둔다. */
private fun KmaWeather.toMidDaily(): List<MidDailyForecastItem> {
    val landByDate: Map<LocalDate, MidLandForecastDay> =
        midLandForecast?.days.orEmpty().associateBy { it.date }
    val taByDate: Map<LocalDate, MidTaForecastDay> =
        midTaForecast?.days.orEmpty().associateBy { it.date }

    return (landByDate.keys + taByDate.keys).sorted().map { date ->
        val land = landByDate[date]
        val ta = taByDate[date]
        MidDailyForecastItem(
            date = date,
            minTemp = ta?.minTemp,
            maxTemp = ta?.maxTemp,
            amPrecipProb = land?.amPrecipProb,
            pmPrecipProb = land?.pmPrecipProb,
            amWeather = land?.amWeather?.type,
            pmWeather = land?.pmWeather?.type,
        )
    }
}

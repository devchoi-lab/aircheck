package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.api.forecast.DailyForecast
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

/** 단기예보를 가져오지 못해 현재 날씨, 시간별, 단기 일별을 만들 수 없을 때 */
class ShortForecastMissingException : IllegalStateException("단기예보가 없다")

/**
 * 한 지역의 날씨 예보 조회 UseCase.
 *
 * - 단기예보가 없으면 실패한다 (현재 날씨, 시간별, 단기 일별이 모두 단기예보에서 온다)
 * - 중기예보(육상, 기온)는 일부 또는 전부 없어도 성공으로 돌려주고, 못 가져온 것을 [WeatherForecast.errors]에 담는다
 * - 일별은 날짜순이다. 같은 날짜는 단기를 우선하되, 단기가 반쪽([DailyForecast.isPartial])이고
 *   중기의 육상과 기온이 둘 다 있으면 그 날 전체를 중기로 쓴다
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
        daily = toDaily(short),
        errors = errors,
    )
}

/** 날짜마다 단기와 중기 중 하나를 고른다. 항목을 섞지 않고 하루 전체를 한쪽에서 가져온다. */
private fun KmaWeather.toDaily(short: ShortForecast): List<DailyForecastItem> {
    val shortByDate = short.dailyForecast.associateBy { it.date }
    val midByDate = toMidDaily().associateBy { it.date }
    // 한쪽만 있는 중기로 바꾸면 반쪽 단기에 있던 값까지 잃는다
    val landDates = midLandForecast?.days.orEmpty().map { it.date }.toSet()
    val taDates = midTaForecast?.days.orEmpty().map { it.date }.toSet()
    val completeMidDates = landDates intersect taDates

    return (shortByDate.keys + midByDate.keys).sorted().map { date ->
        val shortDay = shortByDate[date]
        if (shortDay == null || (shortDay.isPartial && date in completeMidDates)) {
            midByDate.getValue(date)
        } else {
            shortDay.toItem()
        }
    }
}

private fun DailyForecast.toItem() = ShortDailyForecastItem(
    date = date,
    minTemp = minTemp,
    maxTemp = maxTemp,
    amPrecipProb = amPrecipProb,
    pmPrecipProb = pmPrecipProb,
    amSky = amSky,
    pmSky = pmSky,
    amPrecipitationType = amPrecipitationType,
    pmPrecipitationType = pmPrecipitationType,
)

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

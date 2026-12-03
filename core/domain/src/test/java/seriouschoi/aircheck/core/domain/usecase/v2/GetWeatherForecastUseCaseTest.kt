package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.DailyForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.HourlyForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidTaForecast
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidTaForecastDay
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.ShortForecast
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.domain.model.v2.weather.MidDailyForecastItem
import seriouschoi.aircheck.core.domain.model.v2.weather.ShortDailyForecastItem
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
import java.time.Instant
import java.time.LocalDate

class GetWeatherForecastUseCaseTest {

    private val repository = FakeForecastRepository()
    private val useCase = GetWeatherForecastUseCase(repository)

    private val day1 = LocalDate.of(2026, 12, 1)
    private val day4 = LocalDate.of(2026, 12, 4)

    private val hour1 = Instant.parse("2026-12-01T01:00:00Z")
    private val hour2 = Instant.parse("2026-12-01T02:00:00Z")

    @Test
    fun `단기 뒤에 중기가 날짜순으로 이어지고 에러는 없다`() = runTest {
        repository.result = Result.success(
            kma(midLand = midLand(day4), midTa = midTa(day4))
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(listOf(day1, day4), forecast.daily.map { it.date })
        assertTrue(forecast.daily[0] is ShortDailyForecastItem)
        assertTrue(forecast.daily[1] is MidDailyForecastItem)
        assertTrue(forecast.errors.isEmpty())
    }

    @Test
    fun `시간별은 시간순으로 돌려준다`() = runTest {
        repository.result = Result.success(
            kma(midLand = null, midTa = null)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(listOf(hour1, hour2), forecast.hourly.map { it.time })
    }

    @Test
    fun `중기가 한쪽만 없으면 있는 값만 채우고 에러에 기록한다`() = runTest {
        repository.result = Result.success(
            kma(midLand = midLand(day4), midTa = null)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        val mid = forecast.daily.last() as MidDailyForecastItem
        assertEquals(30, mid.amPrecipProb)
        assertEquals(null, mid.minTemp)
        assertEquals(listOf(ForecastError.MID_TA_UNAVAILABLE), forecast.errors)
    }

    @Test
    fun `중기가 둘 다 없으면 단기 일별만 오고 에러가 둘 다 담긴다`() = runTest {
        repository.result = Result.success(
            kma(midLand = null, midTa = null)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(listOf(day1), forecast.daily.map { it.date })
        assertEquals(
            listOf(ForecastError.MID_LAND_UNAVAILABLE, ForecastError.MID_TA_UNAVAILABLE),
            forecast.errors,
        )
    }

    @Test
    fun `같은 날짜가 단기와 중기에 모두 있으면 단기를 쓴다`() = runTest {
        repository.result = Result.success(
            kma(midLand = midLand(day1), midTa = midTa(day1))
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(1, forecast.daily.size)
        assertTrue(forecast.daily[0] is ShortDailyForecastItem)
    }

    @Test
    fun `단기예보가 없으면 실패한다`() = runTest {
        repository.result = Result.success(
            KmaWeather(
                shortForecast = null,
                midLandForecast = midLand(day4),
                midTaForecast = midTa(day4),
            )
        )

        val result = useCase(37.5, 127.0)

        assertTrue(result.exceptionOrNull() is ShortForecastMissingException)
    }

    private class FakeForecastRepository : ForecastRepository {
        var result: Result<KmaWeather> = Result.failure(IllegalStateException("not set"))

        override suspend fun fetch(lat: Double, lng: Double): Result<KmaWeather> = result
    }

    private fun kma(midLand: MidLandForecast?, midTa: MidTaForecast?) = KmaWeather(
        shortForecast = ShortForecast(
            current = CurrentWeather(
                temperature = 20.0,
                feelsLike = 19.0,
                precipitation = 0.0,
                humidity = 50,
                windSpeedMs = 1.0,
                windDirection = 90,
                precipitationType = null,
            ),
            // 서버 순서와 상관없이 시간순으로 나오는지 보려고 일부러 뒤집어 둔다
            hourlyForecast = listOf(hourly(hour2), hourly(hour1)),
            dailyForecast = listOf(
                DailyForecast(
                    date = day1,
                    minTemp = 10.0,
                    maxTemp = 20.0,
                    amPrecipProb = 10,
                    pmPrecipProb = 20,
                    amSky = null,
                    pmSky = null,
                    amPrecipitationType = null,
                    pmPrecipitationType = null,
                ),
            ),
        ),
        midLandForecast = midLand,
        midTaForecast = midTa,
    )

    private fun hourly(time: Instant) = HourlyForecast(
        time = time,
        temperature = 20.0,
        feelsLike = null,
        precipitationProbability = null,
        snowfall = null,
        sky = null,
        precipitationType = null,
    )

    private fun midLand(date: LocalDate) = MidLandForecast(
        days = listOf(
            MidLandForecastDay(
                date = date,
                amPrecipProb = 30,
                pmPrecipProb = 40,
                amWeather = null,
                pmWeather = null,
            ),
        ),
    )

    private fun midTa(date: LocalDate) = MidTaForecast(
        days = listOf(
            MidTaForecastDay(date = date, minTemp = 5, maxTemp = 12),
        ),
    )
}

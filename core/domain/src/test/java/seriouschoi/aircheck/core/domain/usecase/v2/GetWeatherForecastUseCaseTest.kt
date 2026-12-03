package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.CurrentWeather
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.DailyForecast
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
import java.time.LocalDate

class GetWeatherForecastUseCaseTest {

    private val repository = FakeForecastRepository()
    private val useCase = GetWeatherForecastUseCase(repository)

    private val day1 = LocalDate.of(2026, 12, 1)
    private val day4 = LocalDate.of(2026, 12, 4)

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
    fun `단기예보가 없으면 실패한다`() = runTest {
        repository.result = Result.success(
            KmaWeather(shortForecast = null, midLandForecast = midLand(day4), midTaForecast = midTa(day4))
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
            current = CurrentWeather(20.0, 19.0, 0.0, 50, 1.0, 90, null),
            hourlyForecast = emptyList(),
            dailyForecast = listOf(
                DailyForecast(day1, 10.0, 20.0, 10, 20, null, null, null, null)
            ),
        ),
        midLandForecast = midLand,
        midTaForecast = midTa,
    )

    private fun midLand(date: LocalDate) = MidLandForecast(
        listOf(MidLandForecastDay(date, amPrecipProb = 30, pmPrecipProb = 40, amWeather = null, pmWeather = null))
    )

    private fun midTa(date: LocalDate) = MidTaForecast(
        listOf(MidTaForecastDay(date, minTemp = 5, maxTemp = 12))
    )
}

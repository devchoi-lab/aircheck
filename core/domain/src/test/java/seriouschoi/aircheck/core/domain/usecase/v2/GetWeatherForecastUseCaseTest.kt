package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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

    // 단기예보에서 온 값과 중기예보에서 온 값을 값만 보고 구별할 수 있게 서로 다르게 둔다
    private val shortAmPrecipProb = 10
    private val midAmPrecipProb = 30

    @Test
    fun `단기와 중기의 값이 모두 일별에 날짜순으로 담긴다`() = runTest {
        // 단기예보는 day1, 중기예보는 day4를 준다
        repository.result = Result.success(
            kma(midLand = midLand(day4), midTa = midTa(day4))
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(listOf(day1, day4), forecast.daily.map { it.date })
        assertEquals(
            listOf(shortAmPrecipProb, midAmPrecipProb),
            forecast.daily.map { it.amPrecipProb },
        )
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
        // 중기육상예보는 있고 중기기온예보는 없다
        repository.result = Result.success(
            kma(midLand = midLand(day4), midTa = null)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        val day4Item = forecast.daily.last() as MidDailyForecastItem // 최저기온은 중기 항목에만 있다
        assertEquals(midAmPrecipProb, day4Item.amPrecipProb) // 육상예보에서 온 값은 채워진다
        assertNull(day4Item.minTemp) // 기온예보가 없으니 비어 있다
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
    fun `같은 날짜를 단기와 중기가 모두 주면 단기 값을 쓴다`() = runTest {
        // 단기예보와 중기예보가 둘 다 day1을 준다
        repository.result = Result.success(
            kma(midLand = midLand(day1), midTa = midTa(day1))
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        assertEquals(listOf(day1), forecast.daily.map { it.date })
        assertEquals(listOf(shortAmPrecipProb), forecast.daily.map { it.amPrecipProb })
    }

    @Test
    fun `단기가 반쪽이면 기온만 중기기온 값을 쓴다`() = runTest {
        repository.result = Result.success(
            kma(midLand = midLand(day1), midTa = midTa(day1), shortIsPartial = true)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        val day1Item = forecast.daily.single() as ShortDailyForecastItem
        assertEquals(listOf(5.0, 12.0), listOf(day1Item.minTemp, day1Item.maxTemp)) // 중기기온
        assertEquals(shortAmPrecipProb, day1Item.amPrecipProb) // 나머지는 단기
    }

    @Test
    fun `단기가 반쪽이어도 중기기온이 없으면 단기 기온을 쓴다`() = runTest {
        repository.result = Result.success(
            kma(midLand = midLand(day1), midTa = null, shortIsPartial = true)
        )

        val forecast = useCase(37.5, 127.0).getOrThrow()

        val day1Item = forecast.daily.single() as ShortDailyForecastItem
        assertEquals(listOf(10.0, 20.0), listOf(day1Item.minTemp, day1Item.maxTemp))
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

    /** 단기예보는 항상 day1 하루치(오전 강수확률 [shortAmPrecipProb])를 준다 */
    private fun kma(
        midLand: MidLandForecast?,
        midTa: MidTaForecast?,
        shortIsPartial: Boolean = false,
    ) = KmaWeather(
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
                    amPrecipProb = shortAmPrecipProb,
                    pmPrecipProb = 20,
                    amSky = null,
                    pmSky = null,
                    amPrecipitationType = null,
                    pmPrecipitationType = null,
                    isPartial = shortIsPartial,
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

    /** 중기육상예보: [date] 하루치(오전 강수확률 [midAmPrecipProb]) */
    private fun midLand(date: LocalDate) = MidLandForecast(
        days = listOf(
            MidLandForecastDay(
                date = date,
                amPrecipProb = midAmPrecipProb,
                pmPrecipProb = 40,
                amWeather = null,
                pmWeather = null,
            ),
        ),
    )

    /** 중기기온예보: [date] 하루치 */
    private fun midTa(date: LocalDate) = MidTaForecast(
        days = listOf(
            MidTaForecastDay(date = date, minTemp = 5, maxTemp = 12),
        ),
    )
}

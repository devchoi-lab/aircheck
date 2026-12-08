package seriouschoi.aircheck.core.weatherapi

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.MidLandWeatherType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.PrecipitationType
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.SkyCondition
import seriouschoi.aircheck.core.weatherapi.TestResponses.json
import seriouschoi.aircheck.core.weatherapi.dto.KmaWeatherDto
import java.time.Instant
import java.time.LocalDate

/** `/weather/forecast` 응답 JSON → 도메인 모델 계약 */
class KmaWeatherMapperTest {

    @Test
    fun `예보 응답을 서버 구조 그대로 옮기고 시각은 Instant로 읽는다`() {
        val weather = json.decodeFromString<KmaWeatherDto>(TestResponses.read("forecast.json")).toDomain()

        val short = weather.shortForecast!!
        assertNull(short.current.feelsLike)
        assertEquals(PrecipitationType.NONE, short.current.precipitationType)
        assertEquals(Instant.parse("2026-12-01T03:00:00Z"), short.hourlyForecast[0].time)
        assertEquals(SkyCondition.MOSTLY_CLOUDY, short.hourlyForecast[0].sky)
        assertEquals(LocalDate.of(2026, 12, 1), short.dailyForecast[0].date)
        assertEquals(true, short.dailyForecast[0].isPartial)
        assertEquals(MidLandWeatherType.OVERCAST_RAIN, weather.midLandForecast!!.days[0].pmWeather!!.type)
        assertNull(weather.midTaForecast)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `서버 enum에 없는 이름이 오면 기본값으로 채우지 않고 실패한다`() {
        json.decodeFromString<KmaWeatherDto>(TestResponses.read("forecast-unknown-enum.json")).toDomain()
    }
}

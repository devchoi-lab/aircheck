package seriouschoi.aircheck.feature.weather.ui.v2.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.weather.ForecastError
import seriouschoi.aircheck.core.domain.model.v2.weather.GasMeasurement
import seriouschoi.aircheck.core.resource.UiText
import java.time.ZoneId

class WeatherPageStateMapperTest {

    private val loaded = WeatherPageState()
        .withForecast(testForecast())
        .withAir(testAirQualityInfo())

    @Test
    fun `값이 없으면 화면에는 대시로 채운다`() {
        val air = testAirQualityInfo(no2 = GasMeasurement(value = null, grade = null))

        val no2 = WeatherPageState().withAir(air).airQuality.no2

        assertEquals(UiText.Empty, no2.value)
        assertEquals(UiText.Empty, no2.grade)
    }

    @Test
    fun `중기예보를 못 받았으면 일별에 안내가 붙고 받았으면 없다`() {
        val complete = WeatherPageState().withForecast(testForecast(errors = emptyList()))
        val missingMid = WeatherPageState().withForecast(
            testForecast(errors = listOf(ForecastError.MID_LAND_UNAVAILABLE)),
        )

        assertNull(complete.forecastByDaily.notice)
        assertNotNull(missingMid.forecastByDaily.notice)
    }

    @Test
    fun `예보 시각은 지역 시간대(한국)로 만든다`() {
        val time = loaded.forecastByTime.items.first().time

        assertEquals(ZoneId.of("Asia/Seoul"), (time as UiText.DateTime).zone)
    }

    @Test
    fun `공기질만 실패하면 공기질 섹션에만 오류가 붙고 예보 내용은 남는다`() {
        val state = loaded.startLoading()
            .withForecastResult(Result.success(testForecast()))
            .withAirResult(Result.failure(IllegalStateException("공기질 실패")))

        assertNull(state.error)
        assertNotNull(state.airQuality.error)
        assertEquals(false, state.airQuality.isLoading)
        assertEquals(loaded.currentWeather.temperature.text(), state.currentWeather.temperature.text())
    }

    @Test
    fun `예보가 실패해도 이미 받은 내용은 남고 페이지 오류가 붙는다`() {
        val state = loaded.startLoading()
            .withForecastResult(Result.failure(IllegalStateException("예보 실패")))
            .withAirResult(Result.success(testAirQualityInfo()))

        assertNotNull(state.error)
        assertEquals(false, state.currentWeather.isLoading)
        assertEquals(loaded.currentWeather.temperature.text(), state.currentWeather.temperature.text())
    }

    /** UiText는 값 비교가 안 돼서 비교할 수 있는 문자열로 바꾼다 */
    private fun UiText.text(): String = when (this) {
        is UiText.DynamicString -> value
        is UiText.StringResource -> "$resId:${args.toList()}"
        is UiText.DateTime -> "$instant@$zone:$skeleton"
    }
}

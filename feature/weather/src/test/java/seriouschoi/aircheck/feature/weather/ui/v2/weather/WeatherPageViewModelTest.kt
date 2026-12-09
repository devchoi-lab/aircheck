@file:OptIn(ExperimentalCoroutinesApi::class)

package seriouschoi.aircheck.feature.weather.ui.v2.weather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.api.air.AirQualityApiResult
import seriouschoi.aircheck.core.domain.model.v2.api.air.MeasurementFlag
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.ShortForecastApiResult
import seriouschoi.aircheck.core.domain.model.v2.api.forecast.KmaWeatherApiResult
import seriouschoi.aircheck.core.domain.repository.AirMeasurementRepository
import seriouschoi.aircheck.core.domain.repository.ForecastRepository
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.core.domain.usecase.v2.GetAirQualityUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherForecastUseCase
import java.time.Instant

class WeatherPageViewModelTest {

    private val forecastRepository = FakeForecastRepository()
    private val airRepository = FakeAirRepository()
    private val seoul = WeatherPageIntent.Show(lat = 37.5, lng = 127.0)
    private val busan = WeatherPageIntent.Show(lat = 35.1, lng = 129.0)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = WeatherPageViewModel(
        getWeatherForecast = GetWeatherForecastUseCase(forecastRepository),
        getAirQuality = GetAirQualityUseCase(airRepository),
    )

    @Test
    fun `예보와 공기질은 따로 성공하고 따로 실패한다`() {
        airRepository.result = Result.failure(IllegalStateException("공기질 실패"))
        val viewModel = viewModel()

        viewModel.onIntent(seoul)

        val state = viewModel.state.value
        // 예보는 받아서 내용이 채워졌고 페이지 오류는 없다. 공기질만 자기 섹션에 오류가 붙는다
        assertTrue(state.currentWeather.temperature is UiText.StringResource)
        assertNull(state.error)
        assertNotNull(state.airQuality.error)
    }

    @Test
    fun `공기질이 아직 안 와도 예보는 먼저 보인다`() {
        airRepository.gate = CompletableDeferred()
        val viewModel = viewModel()

        viewModel.onIntent(seoul)

        val state = viewModel.state.value
        assertTrue(state.currentWeather.temperature is UiText.StringResource)
        assertEquals(false, state.currentWeather.isLoading)
        assertEquals(true, state.airQuality.isLoading)
    }

    @Test
    fun `페이지가 다시 보이면 새로 받는다`() {
        val viewModel = viewModel()

        viewModel.onIntent(seoul)
        viewModel.onIntent(seoul)

        assertEquals(2, forecastRepository.calls)
        assertEquals(2, airRepository.calls)
    }

    @Test
    fun `새 요청이 오면 이전 요청의 결과는 반영하지 않는다`() {
        val firstResponse = CompletableDeferred<Unit>()
        airRepository.gate = firstResponse
        airRepository.result = Result.success(airQuality(stationName = "서울"))
        val viewModel = viewModel()
        viewModel.onIntent(seoul)

        airRepository.gate = null
        airRepository.result = Result.success(airQuality(stationName = "부산"))
        viewModel.onIntent(busan)
        firstResponse.complete(Unit) // 서울의 응답이 늦게 도착한다

        val station = viewModel.state.value.airQuality.mainStation as UiText.DynamicString
        assertEquals("부산", station.value)
    }

    @Test
    fun `새로고침은 지금 위치를 다시 받는다`() {
        val viewModel = viewModel()
        viewModel.onIntent(seoul)

        viewModel.onIntent(WeatherPageIntent.Refresh)

        assertEquals(2, forecastRepository.calls)
        assertEquals(2, airRepository.calls)
    }

    @Test
    fun `위치가 바뀌면 이전 위치의 내용을 비우고 새로 받는다`() {
        val viewModel = viewModel()
        viewModel.onIntent(seoul)

        airRepository.gate = CompletableDeferred()
        viewModel.onIntent(busan)

        // 부산의 공기질이 오기 전에 서울 값이 남아 있으면 안 된다
        assertEquals(UiText.Empty, viewModel.state.value.airQuality.mainStation)
        assertEquals(2, airRepository.calls)
    }

    private class FakeForecastRepository : ForecastRepository {
        var calls = 0
        var result: Result<KmaWeatherApiResult> = Result.success(kmaWeather())

        override suspend fun fetch(lat: Double, lng: Double): Result<KmaWeatherApiResult> {
            calls++
            return result
        }
    }

    private class FakeAirRepository : AirMeasurementRepository {
        var calls = 0
        var result: Result<AirQualityApiResult> = Result.success(airQuality())

        /** 정하면 완료될 때까지 응답하지 않는다 */
        var gate: CompletableDeferred<Unit>? = null

        override suspend fun fetch(lat: Double, lng: Double): Result<AirQualityApiResult> {
            calls++
            val response = result // 요청한 시점의 응답
            gate?.await()
            return response
        }
    }
}

private fun kmaWeather() = KmaWeatherApiResult(
    shortForecast = ShortForecastApiResult(
        current = ShortForecastApiResult.Current(
            temperature = 20.0,
            feelsLike = 19.0,
            precipitation = 0.0,
            humidity = 50,
            windSpeedMs = 1.0,
            windDirection = 90,
            precipitationType = null,
        ),
        hourlyForecast = emptyList(),
        dailyForecast = emptyList(),
    ),
    midLandForecast = null,
    midTaForecast = null,
)

private fun airQuality(stationName: String = "중구") = AirQualityApiResult(
    stationName = stationName,
    sidoName = "서울",
    dataTime = Instant.parse("2026-12-01T00:00:00Z"),
    pm10 = 30, pm10Station = "중구", pm10GradeAirKorea = 2, pm10Flag = MeasurementFlag.NORMAL,
    pm25 = 15, pm25Station = "중구", pm25GradeAirKorea = 2, pm25Flag = MeasurementFlag.NORMAL,
    khaiValue = null, khaiGrade = null,
    so2 = null, so2GradeAirKorea = null, so2Flag = MeasurementFlag.NORMAL,
    co = null, coGradeAirKorea = null, coFlag = MeasurementFlag.NORMAL,
    o3 = null, o3GradeAirKorea = null, o3Flag = MeasurementFlag.NORMAL,
    no2 = null, no2GradeAirKorea = null, no2Flag = MeasurementFlag.NORMAL,
)

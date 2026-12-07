package seriouschoi.aircheck.feature.weather.ui.v2.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.usecase.v2.GetAirQualityUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherForecastUseCase
import javax.inject.Inject

/**
 * 날씨 페이지의 ViewModel. 한 위치의 날씨 로딩과 상태만 맡는다.
 *
 * 보여 줄 위치는 [WeatherPageIntent.Show]로 받는다. 수명은 화면(네비게이션 엔트리)을 따라서,
 * 페이지가 화면에서 사라졌다 돌아와도 상태가 남고, 새로 받는 동안 이전 내용을 보여 준다.
 */
@HiltViewModel
internal class WeatherPageViewModel @Inject constructor(
    private val getWeatherForecast: GetWeatherForecastUseCase,
    private val getAirQuality: GetAirQualityUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherPageState())
    val state: StateFlow<WeatherPageState> = _state.asStateFlow()

    private val intents = Channel<WeatherPageIntent>(Channel.UNLIMITED)

    init {
        viewModelScope.launch {
            // 새 Intent가 오면 하던 로딩은 취소된다. 지금은 모든 Intent가 로딩이라 괜찮지만,
            // 로딩을 끊으면 안 되는 Intent가 생기면 흐름을 나눠야 한다
            intents.receiveAsFlow().collectLatest(::handle)
        }
    }

    fun onIntent(intent: WeatherPageIntent) {
        intents.trySend(intent)
    }

    private suspend fun handle(intent: WeatherPageIntent) {
        val location = when (intent) {
            is WeatherPageIntent.Show -> Coordinate(latitude = intent.lat, longitude = intent.lng)
            WeatherPageIntent.Refresh -> _state.value.location ?: return
        }
        load(location)
    }

    private suspend fun load(location: Coordinate): Unit = coroutineScope {
        _state.update {
            // 같은 위치면 받아 둔 내용을 새 결과가 올 때까지 남기고, 위치가 바뀌면 비운다
            val base = if (it.location == location) it else WeatherPageState(location = location)
            base.startLoading()
        }

        // 예보와 공기질은 동시에 받고, 먼저 온 것부터 화면에 반영한다
        launch {
            val result = getWeatherForecast(location.latitude, location.longitude)
            _state.update { it.withForecastResult(result) }
        }
        launch {
            val result = getAirQuality(location.latitude, location.longitude)
            _state.update { it.withAirResult(result) }
        }
    }
}

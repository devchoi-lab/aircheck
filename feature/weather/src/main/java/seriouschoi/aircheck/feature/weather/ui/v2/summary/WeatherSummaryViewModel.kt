package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import java.time.LocalDate
import javax.inject.Inject

/**
 * 날씨 요약 화면의 ViewModel. 한 위치의 날씨 상태만 맡는다. (#208)
 *
 * 보여 줄 위치는 [WeatherSummaryIntent.Show]로 받는다.
 */
@HiltViewModel
internal class WeatherSummaryViewModel @Inject constructor(
    private val getWeatherSummary: GetWeatherSummaryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(WeatherSummaryState())
    val state: StateFlow<WeatherSummaryState> = _state.asStateFlow()

    private val intents = Channel<WeatherSummaryIntent>(Channel.UNLIMITED)

    /** 지금 상태의 내용이 어느 위치의 것인지 */
    private var location: Coordinate? = null

    init {
        viewModelScope.launch {
            // 새 Intent가 오면 하던 로딩은 취소된다. 지금은 모든 Intent가 로딩이라 괜찮지만,
            // 로딩을 끊으면 안 되는 Intent가 생기면 흐름을 나눠야 한다
            intents.receiveAsFlow().collectLatest(::handle)
        }
    }

    fun onIntent(intent: WeatherSummaryIntent) {
        intents.trySend(intent)
    }

    private suspend fun handle(intent: WeatherSummaryIntent) {
        when (intent) {
            is WeatherSummaryIntent.Show -> show(Coordinate(intent.lat, intent.lng))
            WeatherSummaryIntent.Refresh -> if (location != null) load()
        }
    }

    private suspend fun show(newLocation: Coordinate) {
        // 위치가 바뀌면 이전 위치의 내용을 비운다. 같은 위치면 새 결과가 올 때까지 남긴다
        if (newLocation != location) _state.value = WeatherSummaryState()
        location = newLocation
        load()
    }

    private suspend fun load() {
        val location = location ?: return
        _state.update { it.startLoading() }
        val result = getWeatherSummary(location.latitude, location.longitude)
        _state.update { it.withResult(result, today = LocalDate.now(LOCATION_ZONE)) }
    }
}

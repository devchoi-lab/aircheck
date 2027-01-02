package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentLocationUseCase
import seriouschoi.aircheck.core.domain.usecase.v2.GetWeatherSummaryUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import seriouschoi.aircheck.feature.weather.ui.v2.common.isFresh
import seriouschoi.aircheck.feature.weather.ui.v2.summary.WeatherSummaryUiState
import seriouschoi.aircheck.feature.weather.ui.v2.summary.startLoading
import seriouschoi.aircheck.feature.weather.ui.v2.summary.withResult
import java.time.Clock
import javax.inject.Inject

/**
 * 현재 위치 날씨 화면의 ViewModel. 위치를 찾고, 찾은 곳의 날씨를 받는다 (#269, #310).
 *
 * 만들어지자마자 위치를 찾는다. 화면이 권한을 받은 뒤에야 이 ViewModel을 만들기 때문이다.
 * 위치는 당기거나 다시 시도할 때만 다시 찾는다. 페이지에 돌아올 때는 날씨만 다시 받는다.
 *
 * @param clock 받은 지 얼마나 됐는지 잰다 (#306). 테스트에서 시간을 옮기려고 주입받는다
 */
@HiltViewModel
internal class CurrentLocationViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val getWeatherSummary: GetWeatherSummaryUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val _state = MutableStateFlow(CurrentLocationState())

    val state: StateFlow<WeatherSummaryUiState> = _state
        .map { it.toUiState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, _state.value.toUiState())

    /**
     * 할 일. 새 일이 오면 하던 일은 취소하고 새것을 한다.
     * 지금은 모두 읽기라 끊겨도 된다. 취소되면 안 되는 일(저장 등)은 여기 두지 않고 usecase가 맡는다
     */
    private val works = Channel<Work>(Channel.UNLIMITED)

    private enum class Work { LOCATE, LOAD }

    init {
        works.trySend(Work.LOCATE)
        viewModelScope.launch {
            works.receiveAsFlow().collectLatest { work ->
                when (work) {
                    Work.LOCATE -> locate()
                    Work.LOAD -> load()
                }
            }
        }
    }

    fun onIntent(intent: CurrentLocationIntent) {
        when (intent) {
            // 할 일이 없으면 보내지 않는다. 보내기만 해도 하던 위치 찾기가 취소되기 때문이다
            CurrentLocationIntent.Shown -> if (needsReload()) works.trySend(Work.LOAD)

            CurrentLocationIntent.Refresh -> works.trySend(Work.LOCATE)

            // 무엇이 실패했는지는 여기서 안다. 화면은 다시 시도만 알린다
            CurrentLocationIntent.Retry -> works.trySend(
                if (needsLocate()) Work.LOCATE else Work.LOAD,
            )
        }
    }

    /** 위치가 있고, 찾는 중·받는 중이 아니고, 받은 지 30분이 지났을 때 (#306) */
    private fun needsReload(): Boolean {
        val current = _state.value
        return current.location != null &&
            !current.locating &&
            !current.ui.isLoading &&
            !isFresh(current.loadedAt, clock.instant())
    }

    /** 위치를 한 번도 못 찾았거나, 마지막으로 찾다가 실패했을 때 */
    private fun needsLocate(): Boolean {
        val current = _state.value
        return current.location == null || current.locateFailed
    }

    private suspend fun locate() {
        _state.update { it.copy(locating = true, locateFailed = false) }
        getCurrentLocation().fold(
            onSuccess = { coordinate ->
                // 위치가 바뀌어도 이전 날씨는 새 결과가 올 때까지 남긴다
                _state.update {
                    it.copy(location = LatLng(coordinate.latitude, coordinate.longitude))
                }
                load()
            },
            onFailure = {
                // 받던 날씨가 있었다면 이 위치 찾기가 취소했다. 받는 중 표시를 끈다
                _state.update {
                    it.copy(
                        locating = false,
                        locateFailed = true,
                        ui = it.ui.copy(isLoading = false),
                    )
                }
            },
        )
    }

    /**
     * 날씨를 받는다. 위치를 찾기 전의 요청은 무시한다.
     *
     * 받은 시각은 요청을 보낸 때로 남긴다. 응답이 늦게 와도 내용은 요청한 때의 것이다
     */
    private suspend fun load() {
        val location = _state.value.location ?: return
        val requestedAt = clock.instant()
        // 위치 찾기를 취소하고 왔을 수 있어서 찾는 중도 끈다.
        // 받는 동안은 시각을 지워서, 중간에 끊기면 돌아왔을 때 다시 받는다.
        // 이름은 서버가 찾아 준다
        _state.update {
            it.copy(locating = false, ui = it.ui.startLoading(locationName = null), loadedAt = null)
        }
        val result = getWeatherSummary(location.lat, location.lng)
        _state.update {
            val ui = it.ui.withResult(result, locationName = null)
            it.copy(ui = ui, loadedAt = requestedAt.takeIf { ui.isComplete })
        }
    }
}

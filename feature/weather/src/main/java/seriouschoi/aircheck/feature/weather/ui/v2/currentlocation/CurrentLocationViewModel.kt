package seriouschoi.aircheck.feature.weather.ui.v2.currentlocation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.usecase.v2.GetCurrentLocationUseCase
import seriouschoi.aircheck.feature.weather.ui.v2.common.LatLng
import javax.inject.Inject

/**
 * 현재 위치 날씨 화면의 ViewModel. 좌표를 한 번 얻는 일만 맡는다 (#269).
 *
 * 만들어지자마자 위치를 찾는다. 화면이 권한을 받은 뒤에야 이 ViewModel을 만들기 때문이다.
 * 한 번 얻은 좌표는 ViewModel이 살아 있는 동안 그대로 쓴다. 당겨서 새로고침하면 다시 찾는다 (#310).
 */
@HiltViewModel
internal class CurrentLocationViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<CurrentLocationUiState>(CurrentLocationUiState.Locating)
    val state: StateFlow<CurrentLocationUiState> = _state.asStateFlow()

    /**
     * 받은 동작. 새 동작이 오면 하던 처리를 취소하고 새것을 한다 (collectLatest).
     *
     * 위치를 찾아 보여 주는 동작뿐이라 마지막 것만 의미가 있다. 늦게 끝난 이전 결과가
     * 마지막 결과를 덮지 않는다. 취소되면 안 되는 일(저장 등)은 여기 두지 않고 usecase가 맡는다
     */
    private val intents = Channel<CurrentLocationIntent>(Channel.UNLIMITED)

    init {
        // 처음 찾기는 다시 시도와 같은 일이다
        intents.trySend(CurrentLocationIntent.Retry)
        viewModelScope.launch {
            intents.receiveAsFlow().collectLatest { intent ->
                when (intent) {
                    CurrentLocationIntent.Retry -> locate()
                    CurrentLocationIntent.Refresh -> relocate()
                }
            }
        }
    }

    fun onIntent(intent: CurrentLocationIntent) {
        intents.trySend(intent)
    }

    /** 찾는 중 화면으로 바꾸고 찾는다 */
    private suspend fun locate() {
        _state.value = CurrentLocationUiState.Locating
        _state.value = getCurrentLocation().toCurrentLocationUiState()
    }

    /** 이전 좌표를 둔 채 다시 찾는다. 못 찾으면 이전 좌표와 날씨를 그대로 두고 실패만 알린다 */
    private suspend fun relocate() {
        val located = _state.value as? CurrentLocationUiState.Located ?: return
        _state.value = located.copy(relocating = true, relocateFailed = false)
        _state.value = getCurrentLocation().fold(
            onSuccess = {
                CurrentLocationUiState.Located(
                    location = LatLng(it.latitude, it.longitude),
                    refreshKey = located.refreshKey + 1,
                )
            },
            onFailure = { located.copy(relocating = false, relocateFailed = true) },
        )
    }
}

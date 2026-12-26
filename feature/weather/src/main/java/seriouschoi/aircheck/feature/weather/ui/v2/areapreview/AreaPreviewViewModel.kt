package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import seriouschoi.aircheck.feature.weather.navigation.v2.WeatherV2Route
import javax.inject.Inject

/**
 * 법정동 날씨 미리보기 화면의 ViewModel. (#228)
 *
 * 라우트([WeatherV2Route.AreaPreview])의 값으로 상태를 만든다.
 * 날씨는 안에 들어가는 요약 화면이 따로 불러온다
 */
@HiltViewModel
internal class AreaPreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val route: WeatherV2Route.AreaPreview = savedStateHandle.toRoute()

    private val _state = MutableStateFlow(
        AreaPreviewUiState(name = route.name, lat = route.lat, lng = route.lng),
    )
    val state: StateFlow<AreaPreviewUiState> = _state.asStateFlow()

    fun onIntent(intent: AreaPreviewIntent) {
        when (intent) {
            // TODO(#228): 저장 기능이 생기면 저장하고, 저장 뒤 이동은 관리 화면이 생기면 정한다
            AreaPreviewIntent.AddClicked -> Unit
        }
    }
}

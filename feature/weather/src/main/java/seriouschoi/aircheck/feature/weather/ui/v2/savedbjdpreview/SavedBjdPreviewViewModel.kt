package seriouschoi.aircheck.feature.weather.ui.v2.savedbjdpreview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * 저장한 동의 날씨 미리보기 화면의 ViewModel (#239)
 *
 * - 보고 있는 동은 화면이 [SavedBjdPreviewIntent.Show]로 알려 준다. 라우트는 모른다
 * - 지금은 할 일이 보여 주기뿐이다. 기능이 붙을 자리로 미리보기 화면과 같은 모양을 둔다
 */
@HiltViewModel
internal class SavedBjdPreviewViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow<SavedBjdPreviewState?>(null)

    /** Show를 받기 전에는 null이다 */
    val state: StateFlow<SavedBjdPreviewState?> = _state.asStateFlow()

    fun onIntent(intent: SavedBjdPreviewIntent) {
        when (intent) {
            is SavedBjdPreviewIntent.Show -> _state.value = SavedBjdPreviewState(
                dongName = intent.dongName,
                lat = intent.lat,
                lng = intent.lng,
            )
        }
    }
}

package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * 법정동 날씨 미리보기 화면의 ViewModel. (#228)
 *
 * 보고 있는 동은 화면이 [AreaPreviewIntent.Show]로 알려 준다. 라우트를 몰라서 내비게이션 밖에서도
 * 쓸 수 있다. 날씨는 안에 들어가는 요약 화면이 따로 불러온다
 */
@HiltViewModel
internal class AreaPreviewViewModel @Inject constructor() : ViewModel() {

    private val _state = MutableStateFlow<AreaPreviewState?>(null)

    /** Show를 받기 전에는 null이다 */
    val state: StateFlow<AreaPreviewState?> = _state.asStateFlow()

    fun onIntent(intent: AreaPreviewIntent) {
        when (intent) {
            is AreaPreviewIntent.Show -> _state.value = AreaPreviewState(
                code = intent.code,
                name = intent.name,
                lat = intent.lat,
                lng = intent.lng,
            )

            // TODO(#228): SaveBjdUseCase를 생성자에 넣고 여기서 부른다.
            //  SavedBjdRepository 구현과 Hilt 바인딩이 아직 없어서, 지금 넣으면 빌드가 깨진다.
            //  저장 뒤 이동은 저장된 법정동 관리 화면이 생기면 정한다
            AreaPreviewIntent.AddClicked -> Unit
        }
    }
}

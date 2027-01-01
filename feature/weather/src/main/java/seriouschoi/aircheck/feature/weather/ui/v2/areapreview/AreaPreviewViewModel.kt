package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import seriouschoi.aircheck.core.domain.repository.SavedBjdLimitExceededException
import seriouschoi.aircheck.core.domain.usecase.v2.SaveBjdUseCase
import javax.inject.Inject

/**
 * 법정동 날씨 미리보기 화면의 ViewModel. (#228)
 *
 * 보고 있는 동은 화면이 [AreaPreviewIntent.Show]로 알려 준다. 라우트를 몰라서 내비게이션 밖에서도
 * 쓸 수 있다. 날씨는 안에 들어가는 요약 화면이 따로 불러온다
 */
@HiltViewModel
internal class AreaPreviewViewModel @Inject constructor(
    private val saveBjd: SaveBjdUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<AreaPreviewState?>(null)

    /** Show를 받기 전에는 null이다 */
    val state: StateFlow<AreaPreviewState?> = _state.asStateFlow()

    private val _effects = Channel<AreaPreviewEffect>(Channel.BUFFERED)
    val effects: Flow<AreaPreviewEffect> = _effects.receiveAsFlow()

    fun onIntent(intent: AreaPreviewIntent) {
        when (intent) {
            is AreaPreviewIntent.Show -> _state.value = AreaPreviewState(
                code = intent.code,
                doName = intent.doName,
                sigunguName = intent.sigunguName,
                dongName = intent.dongName,
                lat = intent.lat,
                lng = intent.lng,
            )

            AreaPreviewIntent.AddClicked -> save()
        }
    }

    /**
     * 보고 있는 동을 저장하고, 끝나면 [AreaPreviewEffect.Saved],
     * 실패하면 [AreaPreviewEffect.SaveFailed]를 알린다. 한도에 닿아 못 저장하면
     * [AreaPreviewEffect.LimitReached]를 알린다 (#293).
     *
     * 화면은 처음 그릴 때 Show를 보내므로 버튼을 누를 때는 상태가 있다. 없으면 순서가 잘못된 것이다.
     * 같은 동을 여러 번 눌러도 덮어쓰기라 막지 않는다
     */
    private fun save() {
        val area = checkNotNull(_state.value) { "Show 전에 AddClicked가 왔다" }
        viewModelScope.launch {
            saveBjd(
                code = area.code,
                doName = area.doName,
                sigunguName = area.sigunguName,
                dongName = area.dongName,
                lat = area.lat,
                lng = area.lng,
            )
                .onSuccess { _effects.trySend(AreaPreviewEffect.Saved) }
                .onFailure { error ->
                    val effect: AreaPreviewEffect = when (error) {
                        is SavedBjdLimitExceededException ->
                            AreaPreviewEffect.LimitReached(error.limit)

                        else -> AreaPreviewEffect.SaveFailed
                    }
                    _effects.trySend(effect)
                }
        }
    }
}

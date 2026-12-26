package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

/**
 * 법정동 날씨 미리보기 화면의 상태. (#228)
 *
 * 지금은 라우트로 받은 값뿐이다. 저장 기능이 생기면 저장 중·저장됨 같은 상태가 여기에 붙는다
 *
 * @param name 화면에 보여 줄 동 이름
 */
internal data class AreaPreviewUiState(
    val name: String,
    val lat: Double,
    val lng: Double,
)

/** 화면에서 일어나는 동작 */
internal sealed interface AreaPreviewIntent {
    /** 추가 버튼을 누름 */
    data object AddClicked : AreaPreviewIntent
}

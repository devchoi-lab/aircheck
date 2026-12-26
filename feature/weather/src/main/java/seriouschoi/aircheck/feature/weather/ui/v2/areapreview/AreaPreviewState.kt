package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

/**
 * 법정동 날씨 미리보기 화면의 상태. (#228)
 *
 * 지금은 보고 있는 동의 값뿐이다. 저장 기능이 생기면 저장 중·저장됨 같은 상태가 여기에 붙는다.
 * 날씨는 요약 화면이 따로 그려서 이 상태를 화면에서 읽지 않는다
 *
 * @param code 법정동 코드. 저장할 때 쓴다
 * @param name 화면에 보여 줄 동 이름
 */
internal data class AreaPreviewState(
    val code: String,
    val name: String,
    val lat: Double,
    val lng: Double,
)

/** 화면에서 일어나는 동작 */
internal sealed interface AreaPreviewIntent {
    /** 이 동을 보여 줌. 화면이 보이거나 값이 바뀔 때 보낸다 */
    data class Show(
        val code: String,
        val name: String,
        val lat: Double,
        val lng: Double,
    ) : AreaPreviewIntent

    /** 추가 버튼을 누름 */
    data object AddClicked : AreaPreviewIntent
}

/** 화면 밖으로 알릴 일 */
internal sealed interface AreaPreviewEffect {
    /** 보고 있는 동을 저장함 */
    data object Saved : AreaPreviewEffect

    /** 저장하지 못함. 버튼이 늘 보이니 다시 누르면 된다 */
    data object SaveFailed : AreaPreviewEffect
}

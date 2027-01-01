package seriouschoi.aircheck.feature.weather.ui.v2.areapreview

/**
 * 법정동 날씨 미리보기 화면의 상태. (#228)
 *
 * 지금은 보고 있는 동의 값뿐이다. 화면은 이 값으로 요약 화면을 그리고, 저장할 때도 이 값을 쓴다.
 * 날씨 자체는 요약 화면이 따로 불러온다
 *
 * @param code 법정동 코드. 저장할 때 쓴다
 * @param doName 시도 이름. 저장할 때 쓴다
 * @param sigunguName 시군구 이름. 저장할 때 쓴다
 * @param dongName 읍면동 이름. 요약 화면 제목과 저장에 쓴다
 */
internal data class AreaPreviewState(
    val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

/** 화면에서 일어나는 동작 */
internal sealed interface AreaPreviewIntent {
    /** 이 동을 보여 줌. 화면이 보이거나 값이 바뀔 때 보낸다 */
    data class Show(
        val code: String,
        val doName: String,
        val sigunguName: String,
        val dongName: String,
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

    /** 저장한 동이 [limit]개라 저장하지 않음 (#293). 다시 눌러도 같으니 지워야 한다고 알린다 */
    data class LimitReached(val limit: Int) : AreaPreviewEffect
}

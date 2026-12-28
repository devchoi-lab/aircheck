package seriouschoi.aircheck.feature.weather.ui.v2.savedbjdpreview

/**
 * 저장한 동의 날씨 미리보기 화면의 상태 (#239)
 *
 * - 지금은 보고 있는 동의 값뿐이다. 날씨는 안에 들어가는 요약 화면이 따로 불러온다
 *
 * @param dongName 읍면동 이름. 요약 화면 제목에 쓴다
 */
internal data class SavedBjdPreviewState(
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

/** 화면에서 일어나는 동작 */
internal sealed interface SavedBjdPreviewIntent {
    /** 이 동을 보여 줌. 화면이 보이거나 값이 바뀔 때 보낸다 */
    data class Show(
        val dongName: String,
        val lat: Double,
        val lng: Double,
    ) : SavedBjdPreviewIntent
}

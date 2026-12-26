package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

/**
 * 저장한 법정동 관리 화면의 상태. (#235)
 *
 * @param isEditing 편집 모드. 동마다 삭제 버튼이 보인다. 목록이 비면 끈다
 */
internal data class SavedBjdListUiState(
    val items: List<SavedBjdItem> = emptyList(),
    val isEditing: Boolean = false,
    val status: Status = Status.LOADING,
) {
    /** [isEditing]에서 만든다. 따로 저장하면 둘이 어긋날 수 있다 */
    val topBarAction: TopBarAction
        get() = if (isEditing) TopBarAction.DONE else TopBarAction.EDIT

    enum class Status {
        /** 첫 목록을 기다림. 로컬 DB라 금방이어서 아무것도 그리지 않는다 */
        LOADING,
        LOADED,

        /** 목록을 읽지 못함. 다시 시도할 수 있다 */
        FAILED,
    }
}

/**
 * 상단 바 오른쪽 버튼. 누르면 보낼 Intent를 함께 갖는다. 글자는 화면이 정한다
 *
 * @param intent 버튼을 누르면 보낸다
 */
internal enum class TopBarAction(val intent: SavedBjdListIntent) {
    EDIT(SavedBjdListIntent.StartEdit),
    DONE(SavedBjdListIntent.FinishEdit),
}

/**
 * 목록 한 줄.
 *
 * @param code 법정동 코드. 목록 키와 삭제에 쓴다
 */
internal data class SavedBjdItem(
    val code: String,
    val name: String,
)

/** 화면에서 일어나는 동작 */
internal sealed interface SavedBjdListIntent {
    /** 편집 모드로 들어감 */
    data object StartEdit : SavedBjdListIntent

    /** 편집 모드를 끝냄 */
    data object FinishEdit : SavedBjdListIntent

    /** 한 줄의 삭제 버튼을 누름 */
    data class DeleteClicked(val code: String) : SavedBjdListIntent

    /** 목록을 읽지 못한 뒤 다시 시도 */
    data object Retry : SavedBjdListIntent
}

/** 화면 밖으로 알릴 일 */
internal sealed interface SavedBjdListEffect {
    /** 지우지 못함. 버튼이 그대로 있어 다시 누르면 된다 */
    data object DeleteFailed : SavedBjdListEffect
}

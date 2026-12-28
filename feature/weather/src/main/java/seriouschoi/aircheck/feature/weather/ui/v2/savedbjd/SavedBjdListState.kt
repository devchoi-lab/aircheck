package seriouschoi.aircheck.feature.weather.ui.v2.savedbjd

import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState

/**
 * 저장한 법정동 관리 화면의 상태. (#235)
 *
 * @param mode 화면 모드. 목록이 비면 [Mode.VIEWING]으로 돌아간다
 */
internal data class SavedBjdListUiState(
    val items: List<SavedBjdItem> = emptyList(),
    val mode: Mode = Mode.VIEWING,
    val status: Status = Status.LOADING,
) {
    /**
     * [mode]에서 만든다. 따로 저장하면 둘이 어긋날 수 있다.
     * 모드는 화면의 상태, 이건 그 상태에서 버튼이 할 일이라 지금은 짝이 맞아도 따로 둔다
     */
    val topBarAction: TopBarAction
        get() = when (mode) {
            Mode.VIEWING -> TopBarAction.EDIT
            Mode.EDITING -> TopBarAction.DONE
        }

    enum class Mode {
        /** 목록만 본다 */
        VIEWING,

        /** 동마다 순서 핸들(왼쪽)과 삭제 버튼(오른쪽)이 보인다 */
        EDITING,
    }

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
 * @param regionLabel "시도 시군구". 같은 이름의 동을 여럿 저장해도 이 줄로 구분한다 (#237)
 * @param lat 법정동 중심 위도. 눌러서 날씨를 볼 때 쓴다 (#239)
 * @param lng 법정동 중심 경도
 * @param weather 현재 날씨 (#243). 아직 못 받았거나 받지 못했으면 null이고, 날씨 없이 이름만 보인다
 */
internal data class SavedBjdItem(
    val code: String,
    val dongName: String,
    val regionLabel: String,
    val lat: Double,
    val lng: Double,
    val weather: SavedBjdWeather? = null,
)

/** 목록 한 줄의 현재 날씨 (#243) */
internal data class SavedBjdWeather(
    val condition: ConditionState,
    val temperature: UiText,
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

    /**
     * 드래그 중 한 칸 지나감. 화면의 목록만 바꾸고 저장하지 않는다 (#236)
     *
     * 목록에 안내 문구·검색 버튼 줄이 섞여 있어 자리(index) 대신 코드로 가리킨다
     */
    data class Move(val fromCode: String, val toCode: String) : SavedBjdListIntent

    /** 드래그를 놓음. 이때 지금 순서를 한 번 저장한다 (#236) */
    data object DragEnded : SavedBjdListIntent
}

/** 화면 밖으로 알릴 일 */
internal sealed interface SavedBjdListEffect {
    /** 지우지 못함. 버튼이 그대로 있어 다시 누르면 된다 */
    data object DeleteFailed : SavedBjdListEffect

    /** 순서를 저장하지 못함. 목록은 저장된 순서로 되돌린다 (#236) */
    data object ReorderFailed : SavedBjdListEffect
}

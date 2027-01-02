package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.annotation.StringRes
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AirGradeColor
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState

/**
 * 날씨 요약 화면의 상태. 서버 응답이 아니라 화면에 보이는 모양대로 정의한다. (#208)
 *
 * - [content] 없음 + [error] 없음: 처음 불러오는 중
 * - [content] 없음 + [error] 있음: 전체 실패. 다시 시도만 할 수 있다
 * - [content] 있음 + [error] 있음: 일부를 못 받았거나 새로고침에 실패했다. 받은 내용은 남긴다
 *
 * @param isLoading 불러오는 중. [content]가 있으면 새로고침 중이다.
 *   현재 위치는 위치를 찾는 중도 여기에 넣는다 (#310)
 * @param locationName 맨 위 줄의 지역 이름. 내용을 받기 전에도 보이게 [content] 밖에 둔다 (#254).
 *   불러오기를 시작하기 전에는 null
 */
internal data class WeatherSummaryUiState(
    val content: WeatherSummaryContent? = null,
    val isLoading: Boolean = false,
    val error: Error? = null,
    val locationName: UiText? = null,
) {
    /**
     * 빠짐없이 받았다. 내용이 있고 오류가 없다.
     * 받은 시각은 이때만 남겨서, 못 받았거나 일부만 받았으면 페이지에 돌아왔을 때 다시 받는다 (#306)
     */
    val isComplete: Boolean get() = content != null && error == null

    /** 화면이 보여 줄 오류. 문구는 화면이 정한다 */
    enum class Error {
        /** 불러오기 실패. 받아 둔 내용이 없으면 더미 위에, 있으면 내용 위에 배너(새로고침 실패) */
        LOAD_FAILED,

        /** 일부 항목을 못 받음. 받은 내용 위에 배너 */
        PARTIAL,

        /**
         * 현재 위치를 못 찾음. 현재 위치 화면만 쓴다 (#310).
         * 받아 둔 날씨가 없으면 더미 위에, 있으면(다시 찾다 실패) 내용 위에 배너
         */
        LOCATE_FAILED,
    }
}

/**
 * 화면에 그릴 날씨. 값이 없는 글자는 [UiText.Empty]("-")다.
 *
 * @param hourly 시간별 예보. 못 받았으면 비어 있다
 * @param daily 일별 예보. 못 받았으면 비어 있다
 * @param air 공기질 상세. 못 받았으면 비어 있다
 */
internal data class WeatherSummaryContent(
    val current: CurrentState,
    val hourly: List<HourlyState>,
    val daily: List<DailyState>,
    val air: List<AirItemState>,
)

/**
 * 상단 메인.
 *
 * @param feelsLike 체감온도. 없으면 null이고 줄을 숨긴다
 * @param airGrade 가장 나쁜 공기질 등급. 없으면 null이고 배지를 숨긴다
 */
internal data class CurrentState(
    val condition: ConditionState,
    val temperature: UiText,
    val feelsLike: UiText?,
    val maxTemperature: UiText,
    val minTemperature: UiText,
    val airGrade: AirGradeState?,
)

/** @param feelsLike 없으면 "-". 줄을 숨기면 카드마다 높이가 달라진다 */
internal data class HourlyState(
    val time: UiText,
    val condition: ConditionState,
    val temperature: UiText,
    val feelsLike: UiText,
)

/** @param precipitationProbability 강수확률. 없거나 0%면 null이고 숨긴다 */
internal data class DailyState(
    val dayOfWeek: UiText,
    val date: UiText,
    val condition: ConditionState,
    val precipitationProbability: UiText?,
    val minTemperature: UiText,
    val maxTemperature: UiText,
)

/** @param grade 등급. 없으면 null이고 "-"로 보인다 */
internal data class AirItemState(
    val name: UiText,
    val value: UiText,
    val grade: AirGradeState?,
)

/** 공기질 등급의 이름과 색. 선언 순서가 에어코리아 1~4등급이다. */
internal enum class AirGradeState(@param:StringRes val label: Int, val color: AirGradeColor) {
    GOOD(R.string.air_grade_good, AirGradeColor.Good),
    BAD(R.string.air_grade_bad, AirGradeColor.Bad),
    HARMFUL(R.string.air_grade_harmful, AirGradeColor.Harmful),
    SEVERE(R.string.air_grade_severe, AirGradeColor.Severe),
}

/**
 * 요약 화면에서 일어나는 동작. 무엇을 할지는 요약 화면을 쓰는 화면이 정한다 (#310).
 *
 * 법정동은 둘 다 날씨만 다시 받고, 현재 위치는 당기면 위치부터 다시 찾는다.
 */
internal sealed interface WeatherSummaryIntent {
    /** 당겨서 새로고침 */
    data object Refresh : WeatherSummaryIntent

    /** 오류 배너의 다시 시도 */
    data object Retry : WeatherSummaryIntent
}

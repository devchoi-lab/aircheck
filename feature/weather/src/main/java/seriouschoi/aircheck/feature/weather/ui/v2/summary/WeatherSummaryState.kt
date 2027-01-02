package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.annotation.StringRes
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AirGradeColor
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.model.v2.weather.WeatherSummary
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText
import seriouschoi.aircheck.feature.weather.ui.v2.common.ConditionState
import java.time.Duration
import java.time.Instant

/**
 * 한 위치의 날씨를 받는 ViewModel이 들고 있는 날씨 상태. (#208)
 *
 * 법정동 날씨와 현재 위치 날씨 ViewModel이 같이 쓴다 (#310). 두 ViewModel은 하는 일이 달라서
 * 나누되, 날씨를 받고 붙이는 일은 같아서 이 상태와 아래 함수를 같이 쓴다. 상속은 쓰지 않는다.
 *
 * 화면에는 [ui]만 내보낸다. 화면이 그리지 않는 값(위치)까지 넘기면 그 값이 바뀔 때도 상태가
 * 새로 나가고, 화면이 쓰면 안 되는 값에 손댈 수 있다.
 *
 * @param location 지금 [ui]의 내용이 어느 위치의 것인지. 위치를 받기 전에는 null
 * @param locationName 보여 줄 지역 이름. null이면 서버가 준 이름을 쓴다
 * @param loadedAt [ui]의 내용을 빠짐없이 받은 요청을 보낸 시각 (#306). 못 받았거나
 *   일부만 받았으면 null이라, 페이지에 돌아왔을 때 다시 받는다
 */
internal data class WeatherSummaryState(
    val location: Coordinate? = null,
    val locationName: String? = null,
    val ui: WeatherSummaryUiState = WeatherSummaryUiState(),
    val loadedAt: Instant? = null,
)

/**
 * 받은 지 이만큼 지나면 페이지에 돌아왔을 때 다시 받는다 (#306).
 *
 * 에어코리아 대기질과 기상청 실황은 한 시간마다 새로 나온다. 그 절반으로 두면, 페이지를 넘길 때마다
 * 부르지 않으면서도 새로 나온 값이 늦어도 30분 안에 보인다.
 *
 * 도메인 규칙이 아니라 이 화면의 정책이라 여기 둔다. 날씨 값이 맞는지가 아니라 "돌아온 화면이 다시
 * 받을지"를 정하는 값이고, 다른 화면(위젯, 알림)은 다른 기준을 쓸 수 있다.
 */
internal val RELOAD_AFTER: Duration = Duration.ofMinutes(30)

/** [now] 기준으로 빠짐없이 받은 지 [RELOAD_AFTER]가 안 지났으면 true. 다시 받지 않아도 된다 */
internal fun WeatherSummaryState.isFresh(now: Instant): Boolean {
    val loadedAt = loadedAt ?: return false
    return Duration.between(loadedAt, now) < RELOAD_AFTER
}

/** 받기 시작. 받아 둔 내용은 남기고 로딩을 켠다. 받은 시각은 지워서, 중간에 끊기면 다시 받게 한다 */
internal fun WeatherSummaryState.loadingStarted(): WeatherSummaryState =
    copy(ui = ui.startLoading(locationName), loadedAt = null)

/**
 * 받은 결과를 붙인다.
 *
 * @param requestedAt 요청을 보낸 시각. 응답이 늦게 와도 내용은 요청한 때의 것이라 이걸로 잰다.
 *   못 받았거나 일부만 받았으면 남기지 않아서, 페이지에 돌아왔을 때 다시 받는다 (#306)
 */
internal fun WeatherSummaryState.loaded(
    result: Result<WeatherSummary>,
    requestedAt: Instant,
): WeatherSummaryState {
    val ui = ui.withResult(result, locationName = locationName)
    val complete = ui.content != null && ui.error == null
    return copy(ui = ui, loadedAt = if (complete) requestedAt else null)
}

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

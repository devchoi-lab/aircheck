package seriouschoi.aircheck.feature.weather.ui.v2.summary

import androidx.annotation.StringRes
import seriouschoi.aircheck.core.designsystem.icon.AcIcon
import seriouschoi.aircheck.core.designsystem.theme.AirGradeColor
import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/**
 * 날씨 요약 ViewModel이 관리하는 상태. 바뀌는 값은 모두 여기 둔다. (#208)
 *
 * 화면에는 [ui]만 내보낸다. 화면이 그리지 않는 값(위치)까지 넘기면 그 값이 바뀔 때도 상태가
 * 새로 나가고, 화면이 쓰면 안 되는 값에 손댈 수 있다.
 *
 * @param location 지금 [ui]의 내용이 어느 위치의 것인지. [WeatherSummaryIntent.Show] 전에는 null
 * @param locationName 보여 줄 지역 이름. null이면 서버가 준 이름을 쓴다
 */
internal data class WeatherSummaryState(
    val location: Coordinate? = null,
    val locationName: String? = null,
    val ui: WeatherSummaryUiState = WeatherSummaryUiState(),
)

/**
 * 날씨 요약 화면의 상태. 서버 응답이 아니라 화면에 보이는 모양대로 정의한다. (#208)
 *
 * - [content] 없음 + [error] 없음: 처음 불러오는 중
 * - [content] 없음 + [error] 있음: 전체 실패. 다시 시도만 할 수 있다
 * - [content] 있음 + [error] 있음: 일부를 못 받았거나 새로고침에 실패했다. 받은 내용은 남긴다
 *
 * @param isLoading 불러오는 중. [content]가 있으면 새로고침 중이다
 */
internal data class WeatherSummaryUiState(
    val content: WeatherSummaryContent? = null,
    val isLoading: Boolean = false,
    val error: Error? = null,
) {
    /** 화면이 보여 줄 오류. 문구는 화면이 정한다 */
    enum class Error {
        /** 불러오기 실패. 받아 둔 내용이 없으면 전체 오류 화면, 있으면 배너(새로고침 실패) */
        LOAD_FAILED,

        /** 일부 항목을 못 받음. 받은 내용 위에 배너 */
        PARTIAL,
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
    val locationName: UiText,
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

/** 날씨 상태의 이름과 아이콘. 서버의 WeatherCondition과 짝이다. */
internal enum class ConditionState(@param:StringRes val label: Int, val icon: AcIcon) {
    CLEAR(R.string.weather_condition_clear, AcIcon.Clear),
    MOSTLY_CLOUDY(R.string.weather_condition_mostly_cloudy, AcIcon.MostlyCloudy),
    OVERCAST(R.string.weather_condition_overcast, AcIcon.Overcast),
    SHOWER(R.string.weather_condition_shower, AcIcon.Shower),
    RAIN(R.string.weather_condition_rain, AcIcon.Rain),
    SNOW(R.string.weather_condition_snow, AcIcon.Snow),
    RAIN_SNOW(R.string.weather_condition_rain_snow, AcIcon.RainSnow),

    /** 값이 없거나 모르는 값 */
    UNKNOWN(R.string.weather_condition_unknown, AcIcon.UnknownWeather),
}

/** 공기질 등급의 이름과 색. 선언 순서가 에어코리아 1~4등급이다. */
internal enum class AirGradeState(@param:StringRes val label: Int, val color: AirGradeColor) {
    GOOD(R.string.air_grade_good, AirGradeColor.Good),
    BAD(R.string.air_grade_bad, AirGradeColor.Bad),
    HARMFUL(R.string.air_grade_harmful, AirGradeColor.Harmful),
    SEVERE(R.string.air_grade_severe, AirGradeColor.Severe),
}

/** 화면에서 일어나는 동작 */
internal sealed interface WeatherSummaryIntent {
    /**
     * 이 위치의 날씨를 보여 주기. 화면이 보일 때 보낸다
     *
     * @param locationName 보여 줄 지역 이름. null이면 서버가 준 이름을 쓴다
     */
    data class Show(
        val lat: Double,
        val lng: Double,
        val locationName: String?,
    ) : WeatherSummaryIntent

    /** 다시 받기 (실패 후 다시 시도) */
    data object Refresh : WeatherSummaryIntent
}

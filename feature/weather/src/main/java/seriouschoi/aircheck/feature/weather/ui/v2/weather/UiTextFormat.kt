package seriouschoi.aircheck.feature.weather.ui.v2.weather

import seriouschoi.aircheck.core.resource.R
import seriouschoi.aircheck.core.resource.UiText

/*
 * 이 화면에서만 쓰는 UiText 변환. 단위별 숫자 포맷과 날짜·시각은 core:resource의 UiTextFormat.kt에 있다.
 */

/** 에어코리아 등급. 예: 등급 2 */
internal fun Int?.toGradeText(): UiText =
    this?.let { UiText.StringResource(R.string.weather_v2_grade, it) } ?: UiText.Empty

/**
 * 임시. 값을 `toString()` 그대로 보여 준다 (예: enum의 코드 이름 `MOSTLY_CLOUDY`).
 *
 * 로케일에 맞는 문구가 아니라서 사용자에게 보여 줄 최종 표현이 아니다.
 * 하늘상태·강수타입에 아이콘과 문자열 리소스를 입히면 그 변환으로 대체하고 지운다.
 */
internal fun Any?.toNameText(): UiText = this?.let { UiText.DynamicString(it.toString()) } ?: UiText.Empty

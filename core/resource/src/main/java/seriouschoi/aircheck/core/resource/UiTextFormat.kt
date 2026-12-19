package seriouschoi.aircheck.core.resource

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/*
 * 숫자 값 → 단위가 붙은 UiText.
 *
 * 숫자는 문자열로 만들지 않고 리소스의 인자로 넘긴다. 그래야 화면이 그릴 때 현재 로케일로 포맷된다.
 * 값이 없으면 [UiText.Empty]("-")다.
 */

private fun Double?.toText(resId: Int): UiText =
    this?.let { UiText.StringResource(resId, it) } ?: UiText.Empty

private fun Int?.toText(resId: Int): UiText =
    this?.let { UiText.StringResource(resId, it) } ?: UiText.Empty

/** 소수 기온. 예: 21.3° */
fun Double?.toTemperatureText(): UiText = toText(R.string.format_degree_decimal)

/** 정수 기온. 예: 14° */
fun Int?.toTemperatureText(): UiText = toText(R.string.format_degree_int)

/** 각도(풍향). 예: 158° */
fun Int?.toAngleText(): UiText = toText(R.string.format_degree_int)

fun Int?.toPercentText(): UiText = toText(R.string.format_percent)

fun Double?.toMillimeterText(): UiText = toText(R.string.format_mm)

/** 속도. 예: 2.4m/s */
fun Double?.toSpeedText(): UiText = toText(R.string.format_mps)

/** 공기 1m³에 든 마이크로그램. 예: 45μg/m³ */
fun Int?.toMicrogramPerCubicMeterText(): UiText = toText(R.string.format_microgram_per_m3)

fun Double?.toPpmText(): UiText = toText(R.string.format_ppm)

/** 단위를 아직 정하지 않은 소수 값 */
fun Double?.toDecimalText(): UiText = toText(R.string.format_decimal)

/** 시(hour). 예: 15시, 3 PM (로케일이 정한다). [zone]이 null이면 기기 시간대 */
fun Instant.toHourText(zone: ZoneId? = null): UiText = UiText.DateTime(this, zone, "j")

/** 24시간제 시(hour). 예: 15시. 폭이 좁은 곳에 쓴다. [zone]이 null이면 기기 시간대 */
fun Instant.toHour24Text(zone: ZoneId? = null): UiText = UiText.DateTime(this, zone, "H")

/** 날짜와 시각. 예: 12/6 15:30 */
fun Instant.toDateTimeText(zone: ZoneId? = null): UiText = UiText.DateTime(this, zone, "Mdjm")

/**
 * 날짜. 예: 12/6
 *
 * [LocalDate]는 시간대가 없는 값이라 시간대를 받지 않는다. 시간대에 따라 날짜가 밀리지 않도록
 * UTC 기준 하루의 시작으로 만들어 UTC로 포맷한다.
 */
fun LocalDate.toDateText(): UiText =
    UiText.DateTime(atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC, "Md")

/** 요일. 예: 목. 시간대는 [toDateText]와 같은 이유로 UTC를 쓴다. */
fun LocalDate.toDayOfWeekText(): UiText =
    UiText.DateTime(atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC, "E")

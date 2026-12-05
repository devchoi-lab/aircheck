package seriouschoi.aircheck.feature.weather.ui.v2.weather.components

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 값이 없으면 "-"로 보여 준다 */
private const val EMPTY = "-"

private val KST = ZoneId.of("Asia/Seoul")
private val hourFormatter = DateTimeFormatter.ofPattern("H시").withZone(KST)
private val timeFormatter = DateTimeFormatter.ofPattern("M/d H:mm").withZone(KST)
private val dateFormatter = DateTimeFormatter.ofPattern("M/d")

internal fun Double?.toTextOrDash(unit: String = ""): String =
    this?.let { String.format(Locale.ROOT, "%.1f%s", it, unit) } ?: EMPTY

internal fun Int?.toTextOrDash(unit: String = ""): String =
    this?.let { "$it$unit" } ?: EMPTY

/** enum처럼 이름으로 보여 줄 값. 아이콘과 문구는 나중에 입힌다 */
internal fun Any?.toNameOrDash(): String = this?.toString() ?: EMPTY

internal fun Instant.toHourText(): String = hourFormatter.format(this)

internal fun Instant.toDateTimeText(): String = timeFormatter.format(this)

internal fun LocalDate.toDateText(): String = dateFormatter.format(this)

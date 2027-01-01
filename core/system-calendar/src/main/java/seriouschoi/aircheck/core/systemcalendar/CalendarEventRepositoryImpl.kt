package seriouschoi.aircheck.core.systemcalendar

import android.content.ContentUris
import android.content.Context
import android.provider.CalendarContract
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import seriouschoi.aircheck.core.domain.model.CalendarEvent
import seriouschoi.aircheck.core.domain.repository.CalendarEventRepository
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton

/**
 * `CalendarEventRepository` 의 안드로이드 시스템 캘린더 어댑터.
 *
 * `ContentResolver` 와 `CalendarContract.Instances` 를 사용해 사용자의 캘린더에서
 * 일정을 읽어와 도메인 모델 [CalendarEvent] 로 매핑한다. core/domain 레이어는
 * 이 클래스의 존재를 모르고, 포트 [CalendarEventRepository] 만 안다.
 *
 * `Instances` 테이블은 `Events` 의 원본 정의를 시간축 위에 펼친 가상 테이블이다.
 * 반복 일정은 CalendarProvider 가 개별 인스턴스로 펼쳐 준다.
 *
 * 종일(all-day) 일정 주의:
 * - BEGIN/END 는 시간대 보정 없이 **UTC 자정** 값이다. 기기 시간대(KST 등)로 바꾸면
 *   09:00 처럼 어긋나고, 시각 범위(`CONTENT_URI/<begin>/<end>`)로 조회하면
 *   어제의 종일 일정이 오늘과 겹쳐 함께 나온다 (#164 리뷰, 에뮬레이터에서 확인).
 * - 그래서 날짜 단위 URI(`CONTENT_BY_DAY_URI/<julianDay>/<julianDay>`)로 조회한다.
 *   START_DAY/END_DAY 는 종일 일정이면 UTC 기준, 시간 일정이면 기기 시간대 기준 날짜라
 *   둘 다 "오늘에 걸친 일정"만 정확히 나온다.
 * - 종일 일정의 시각은 UTC 로 해석해 날짜만 살린다 (시작 00:00, 끝은 다음 날 00:00).
 *
 * 캘린더 권한이 없으면 `SecurityException` 이 발생하는데, 이 어댑터는 그것을
 * 잡아 빈 리스트로 변환한다 — 권한 처리는 UI 레이어 책임이다.
 */
@Singleton
class CalendarEventRepositoryImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CalendarEventRepository {

    // ContentResolver.query 는 블로킹 IO 라 IO 디스패처에서 돌린다 (main-safe).
    override suspend fun getTodayEvents(): List<CalendarEvent> = withContext(Dispatchers.IO) {
        val today = LocalDate.now()
        queryInstancesByDay(today.toJulianDay())
    }

    private fun queryInstancesByDay(julianDay: Int): List<CalendarEvent> {
        val events = mutableListOf<CalendarEvent>()

        val projection = arrayOf(
            CalendarContract.Instances.EVENT_ID,
            CalendarContract.Instances.TITLE,
            CalendarContract.Instances.EVENT_LOCATION,
            CalendarContract.Instances.BEGIN,
            CalendarContract.Instances.END,
            CalendarContract.Instances.ALL_DAY,
            CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
        )

        // 날짜(Julian day) 범위를 URI 에 넣어 조회한다. 시작/끝이 같으면 그 하루에 걸친 인스턴스.
        val builder = CalendarContract.Instances.CONTENT_BY_DAY_URI.buildUpon()
        ContentUris.appendId(builder, julianDay.toLong())
        ContentUris.appendId(builder, julianDay.toLong())

        // 종일 일정을 먼저, 그다음 시작 시각 순. (종일의 BEGIN 은 UTC 자정이라 BEGIN 만으로 정렬하면 섞인다)
        val sortOrder =
            "${CalendarContract.Instances.ALL_DAY} DESC, ${CalendarContract.Instances.BEGIN} ASC"

        val contentResolver = context.contentResolver
        val cursor = try {
            contentResolver.query(builder.build(), projection, null, null, sortOrder)
        } catch (e: SecurityException) {
            null
        }

        cursor?.use {
            val idIndex = it.getColumnIndex(CalendarContract.Instances.EVENT_ID)
            val titleIndex = it.getColumnIndex(CalendarContract.Instances.TITLE)
            val locationIndex = it.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
            val startIndex = it.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endIndex = it.getColumnIndex(CalendarContract.Instances.END)
            val allDayIndex = it.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            val calendarNameIndex =
                it.getColumnIndex(CalendarContract.Instances.CALENDAR_DISPLAY_NAME)

            while (it.moveToNext()) {
                val isAllDay = it.getInt(allDayIndex) == 1
                // 종일 일정은 UTC 자정 값이라 UTC 로 해석해야 날짜가 맞는다.
                val zone: ZoneId = if (isAllDay) ZoneOffset.UTC else ZoneId.systemDefault()

                events.add(
                    CalendarEvent(
                        id = it.getLong(idIndex),
                        title = it.getString(titleIndex) ?: "",
                        location = it.getString(locationIndex),
                        startTime = it.getLong(startIndex).toLocalDateTime(zone),
                        endTime = it.getLong(endIndex).toLocalDateTime(zone),
                        isAllDay = isAllDay,
                        calendarName = it.getString(calendarNameIndex),
                    ),
                )
            }
        }

        return events
    }

    private fun Long.toLocalDateTime(zone: ZoneId): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(this), zone)

    /** CalendarContract 가 쓰는 Julian day 번호. 1970-01-01 = 2440588. */
    private fun LocalDate.toJulianDay(): Int = (toEpochDay() + JULIAN_DAY_OF_EPOCH).toInt()

    private companion object {
        const val JULIAN_DAY_OF_EPOCH = 2_440_588L
    }
}

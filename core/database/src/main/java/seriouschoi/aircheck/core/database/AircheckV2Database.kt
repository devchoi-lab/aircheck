package seriouschoi.aircheck.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * 새 코드가 함께 쓰는 로컬 DB. (#228)
 *
 * 옛 `AircheckDatabase`(:core:data, aircheck.db)와 따로 둔다. 옛 DB는 옛 캘린더 기능과 함께 정리될
 * 대상이라, 새 테이블을 얹으면 옛 코드에 묶인다.
 * 법정동 검색 결과 캐시처럼 저장 법정동과 관계를 맺을 테이블도 이 DB에 둔다.
 *
 * 테이블 이름은 `_tbl`로 끝낸다 (#242). 테이블 이름은 IDE에서 사용처로 잡히지 않아 검색으로 찾는데,
 * JOIN이 생기면 여러 DAO에 퍼진다. 접미사가 있으면 `saved_bjd_tbl`처럼 검색해 쿼리만 골라낼 수 있다.
 * 상수로 두는 방법은 리터럴과 섞어 쓰면 빠지는 곳이 생겨서 쓰지 않는다.
 */
@Database(
    entities = [SavedBjdEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AircheckV2Database : RoomDatabase() {
    abstract fun savedBjdDao(): SavedBjdDao

    companion object {
        const val DB_NAME = "aircheck_v2.db"
    }
}

package seriouschoi.aircheck.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * 새 코드가 함께 쓰는 로컬 DB (#228)
 *
 * - 옛 `AircheckDatabase`(:core:data)는 #249에서 지웠다. 이미 깔린 기기에 옛 DB 파일이 남아도
 *   아무도 열지 않는다. 출시 전이라 옮길 데이터가 없다
 * - 저장 법정동과 관계를 맺을 테이블(검색 결과 캐시 등)도 여기 둔다
 * - 테이블 이름은 `_tbl`로 끝낸다. IDE가 사용처로 못 잡아 검색으로 찾는다 (#242)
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

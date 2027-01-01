package seriouschoi.aircheck.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * 저장한 법정동 쿼리.
 *
 * minSdk 26의 SQLite는 UPSERT 문법(3.24+)이 없어서, 순서를 지키는 저장은 트랜잭션으로 묶는다
 */
@Dao
interface SavedBjdDao {

    /**
     * 저장한다 (#236).
     * 같은 코드가 있으면 이름·좌표만 덮어쓰고(바뀌었을 수 있다) 자리는 그대로, 없으면 맨 끝에 붙인다.
     * 새 동인데 이미 [limit]개면 넣지 않고 [SavedBjdFullException]을 던진다 (#293)
     */
    @Transaction
    suspend fun save(info: SavedBjdInfo, limit: Int) {
        if (updateInfo(info) > 0) return
        if (count() >= limit) throw SavedBjdFullException(limit)
        insert(
            SavedBjdEntity(
                code = info.code,
                doName = info.doName,
                sigunguName = info.sigunguName,
                dongName = info.dongName,
                lat = info.lat,
                lng = info.lng,
                orderIdx = nextOrderIdx(),
            ),
        )
    }

    /** 순서대로 관찰한다 */
    @Query("SELECT * FROM saved_bjd_tbl ORDER BY orderIdx")
    fun observeAll(): Flow<List<SavedBjdEntity>>

    @Query("DELETE FROM saved_bjd_tbl WHERE code = :code")
    suspend fun delete(code: String)

    /**
     * [codes] 순서대로 다시 번호를 매긴다 (#236).
     * 한 트랜잭션이라 관찰하는 쪽에는 새 목록이 한 번만 간다. 저장한 동 전체를 넘긴다
     */
    @Transaction
    suspend fun reorder(codes: List<String>) {
        codes.forEachIndexed { index, code -> updateOrderIdx(code = code, orderIdx = index) }
    }

    /** 이름·좌표만 바꾼다. 바뀐 줄 수를 돌려준다. [save]에서만 쓴다 */
    @Update(entity = SavedBjdEntity::class)
    suspend fun updateInfo(info: SavedBjdInfo): Int

    /** [save]에서만 쓴다 */
    @Insert
    suspend fun insert(entity: SavedBjdEntity)

    /** 저장한 동의 수. [save]에서만 쓴다 */
    @Query("SELECT COUNT(*) FROM saved_bjd_tbl")
    suspend fun count(): Int

    /** 맨 끝 다음 번호. 비어 있으면 0. [save]에서만 쓴다 */
    @Query("SELECT COALESCE(MAX(orderIdx) + 1, 0) FROM saved_bjd_tbl")
    suspend fun nextOrderIdx(): Int

    /** [reorder]에서만 쓴다 */
    @Query("UPDATE saved_bjd_tbl SET orderIdx = :orderIdx WHERE code = :code")
    suspend fun updateOrderIdx(code: String, orderIdx: Int)
}

/**
 * 저장한 동이 이미 [limit]개라 새 동을 넣지 않았다 (#293)
 *
 * 이 모듈은 도메인을 모르니 도메인 예외를 못 던진다. 저장소 구현이 도메인 예외로 바꾼다
 */
class SavedBjdFullException(val limit: Int) : Exception("저장한 동이 이미 ${limit}개다")

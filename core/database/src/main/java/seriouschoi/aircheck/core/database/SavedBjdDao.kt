package seriouschoi.aircheck.core.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedBjdDao {

    /** 저장한다. 같은 코드가 이미 있으면 덮어쓴다 (이름·좌표가 바뀌었을 수 있다) */
    @Upsert
    suspend fun upsert(entity: SavedBjdEntity)

    /**
     * 저장한 순서로 관찰한다. 순서 컬럼은 정렬 기능(#236) 때 넣고, 그 전까지는 rowid 순서다.
     * 덮어쓰기(upsert)는 rowid를 바꾸지 않아서 다시 저장해도 자리가 그대로다
     */
    @Query("SELECT * FROM saved_bjd ORDER BY rowid")
    fun observeAll(): Flow<List<SavedBjdEntity>>

    @Query("DELETE FROM saved_bjd WHERE code = :code")
    suspend fun delete(code: String)
}

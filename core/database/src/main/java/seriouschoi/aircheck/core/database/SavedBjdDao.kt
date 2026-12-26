package seriouschoi.aircheck.core.database

import androidx.room.Dao
import androidx.room.Upsert

@Dao
interface SavedBjdDao {

    /** 저장한다. 같은 코드가 이미 있으면 덮어쓴다 (이름·좌표가 바뀌었을 수 있다) */
    @Upsert
    suspend fun upsert(entity: SavedBjdEntity)
}

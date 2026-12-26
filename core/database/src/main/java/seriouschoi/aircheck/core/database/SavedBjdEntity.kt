package seriouschoi.aircheck.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사용자가 저장한 법정동. (#228)
 *
 * @param code 법정동 코드 (10자리, 서버와 같음). 같은 동은 한 줄만 둔다
 * @param name 화면에 보여 줄 동 이름
 */
@Entity(tableName = "saved_bjd")
data class SavedBjdEntity(
    @PrimaryKey val code: String,
    val name: String,
    val lat: Double,
    val lng: Double,
)

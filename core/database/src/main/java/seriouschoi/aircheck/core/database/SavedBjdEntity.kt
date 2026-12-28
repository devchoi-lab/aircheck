package seriouschoi.aircheck.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 사용자가 저장한 법정동. (#228)
 *
 * @param code 법정동 코드 (10자리, 서버와 같음). 같은 동은 한 줄만 둔다
 * @param doName 시도 이름
 * @param sigunguName 시군구 이름
 * @param dongName 읍면동 이름
 * @param orderIdx 목록 순서. 작을수록 위다. 지워서 생긴 빈 번호는 그대로 둔다 (#236)
 */
@Entity(tableName = "saved_bjd_tbl")
data class SavedBjdEntity(
    @PrimaryKey val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
    val orderIdx: Int,
)

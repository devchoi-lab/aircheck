package seriouschoi.aircheck.core.database

/**
 * [SavedBjdEntity]에서 순서를 뺀 값. 저장할 때 넘긴다 (#236)
 *
 * 순서는 DB가 정한다. 새 동은 맨 끝, 이미 있는 동은 제자리다
 */
data class SavedBjdInfo(
    val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

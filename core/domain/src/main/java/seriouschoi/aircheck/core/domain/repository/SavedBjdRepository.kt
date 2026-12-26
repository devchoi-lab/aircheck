package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd

/**
 * 저장한 법정동 (Port, #228)
 *
 * 실패는 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 * 저장 방식(Room 등)은 어댑터가 정한다.
 */
interface SavedBjdRepository {
    /** [bjd]를 저장한다 */
    suspend fun save(bjd: SavedBjd): Result<Unit>
}

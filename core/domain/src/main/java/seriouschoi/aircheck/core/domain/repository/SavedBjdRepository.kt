package seriouschoi.aircheck.core.domain.repository

import kotlinx.coroutines.flow.Flow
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

    /**
     * 저장한 법정동을 저장한 순서로 관찰한다. 저장·삭제하면 새 목록이 온다 (#235)
     *
     * 읽기에 실패하면 Flow가 예외로 끝난다
     */
    fun observeAll(): Flow<List<SavedBjd>>

    /** [code]인 동을 지운다. 없으면 아무 일도 없다 (#235) */
    suspend fun delete(code: String): Result<Unit>
}

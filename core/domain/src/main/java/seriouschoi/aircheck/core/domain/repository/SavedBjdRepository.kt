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
    /**
     * [bjd]를 저장한다
     *
     * 새 동인데 이미 [limit]개면 저장하지 않고 [SavedBjdLimitExceededException]으로 실패한다 (#293).
     * 이미 있는 동은 덮어쓰기라 막지 않는다. 개수 확인과 저장은 한 트랜잭션이다
     */
    suspend fun save(bjd: SavedBjd, limit: Int): Result<Unit>

    /**
     * 저장한 법정동을 목록 순서로 관찰한다. 저장·삭제·순서 변경하면 새 목록이 온다 (#235)
     *
     * 새로 저장한 동은 맨 끝에 붙는다. 이미 있는 동을 다시 저장하면 자리는 그대로다
     *
     * 읽기에 실패하면 Flow가 예외로 끝난다
     */
    fun observeAll(): Flow<List<SavedBjd>>

    /** [code]인 동을 지운다. 없으면 아무 일도 없다 (#235) */
    suspend fun delete(code: String): Result<Unit>

    /**
     * 목록을 [codes] 순서로 바꾼다 (#236)
     *
     * 저장한 동 전체를 새 순서대로 넘긴다. 빠진 동의 자리는 정하지 않는다
     */
    suspend fun reorder(codes: List<String>): Result<Unit>
}

/** 저장한 동이 [limit]개라 더 저장할 수 없다 (#293) */
class SavedBjdLimitExceededException(val limit: Int) :
    Exception("저장한 동이 ${limit}개라 더 저장할 수 없다")

package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea

/**
 * 법정동 검색 (Port, #223)
 *
 * 실패(네트워크 오류, 빈 검색어 등으로 서버가 400을 준 경우 등)는 [Result.failure]로 돌려준다.
 * 코루틴 취소는 그대로 던진다.
 */
interface BjdRepository {
    /** [query]가 들어 있는 읍면동. 동 이름이 같은 것부터, 최대 20개 */
    suspend fun search(query: String): Result<List<BjdArea>>
}

package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea
import seriouschoi.aircheck.core.domain.repository.BjdRepository
import javax.inject.Inject

/**
 * 법정동 검색 UseCase. (#226)
 *
 * 빈 검색어와 [MAX_QUERY_LENGTH]를 넘는 검색어는 서버가 400을 준다.
 * 부르는 쪽이 그런 검색어를 보내지 않는다 (화면이 입력을 막는다).
 */
class SearchBjdUseCase @Inject constructor(
    private val repository: BjdRepository,
) {
    suspend operator fun invoke(query: String): Result<List<BjdArea>> = repository.search(query)

    companion object {
        /** 서버 검색어 최대 길이 (서버 #216) */
        const val MAX_QUERY_LENGTH = 30
    }
}

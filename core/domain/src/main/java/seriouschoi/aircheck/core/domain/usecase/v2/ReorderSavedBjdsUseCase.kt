package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import javax.inject.Inject

/**
 * 저장한 법정동 순서 바꾸기 UseCase. (#236)
 *
 * @param codes 저장한 동 전체의 코드를 새 순서대로
 */
class ReorderSavedBjdsUseCase @Inject constructor(
    private val repository: SavedBjdRepository,
) {
    suspend operator fun invoke(codes: List<String>): Result<Unit> = repository.reorder(codes)
}

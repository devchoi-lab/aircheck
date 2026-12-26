package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import javax.inject.Inject

/**
 * 저장한 법정동 삭제 UseCase. (#235)
 *
 * @param code 지울 동의 법정동 코드
 */
class DeleteSavedBjdUseCase @Inject constructor(
    private val repository: SavedBjdRepository,
) {
    suspend operator fun invoke(code: String): Result<Unit> = repository.delete(code)
}

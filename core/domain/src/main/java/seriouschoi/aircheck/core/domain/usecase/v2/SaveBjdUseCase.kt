package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import javax.inject.Inject

/**
 * 법정동 저장 UseCase. (#228)
 *
 * @param code 법정동 코드. 같은 동인지 가리는 값이다
 */
class SaveBjdUseCase @Inject constructor(
    private val repository: SavedBjdRepository,
) {
    suspend operator fun invoke(
        code: String,
        doName: String,
        sigunguName: String,
        dongName: String,
        lat: Double,
        lng: Double,
    ): Result<Unit> = repository.save(
        SavedBjd(
            code = code,
            doName = doName,
            sigunguName = sigunguName,
            dongName = dongName,
            lat = lat,
            lng = lng,
        ),
    )
}

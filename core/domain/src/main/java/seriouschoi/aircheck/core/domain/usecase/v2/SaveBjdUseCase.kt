package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.flow.first
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject

/**
 * 법정동 저장 UseCase. (#228)
 *
 * 저장한 동은 [MAX_SAVED]개까지다 (#293). 한도에 닿았는데 새 동을 저장하면
 * [SavedBjdLimitExceededException]으로 실패한다. 이미 있는 동을 다시 저장하는 건 덮어쓰기라 막지 않는다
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
    ): Result<Unit> {
        val saved: List<SavedBjd> = suspendRunCatching { repository.observeAll().first() }
            .getOrElse { return Result.failure(it) }
        if (saved.size >= MAX_SAVED && saved.none { it.code == code }) {
            return Result.failure(SavedBjdLimitExceededException(MAX_SAVED))
        }
        return repository.save(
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

    companion object {
        /**
         * 저장할 수 있는 동의 수 (#293)
         *
         * 페이저 인디케이터가 동마다 점을 하나씩 한 줄에 전부 그려서, 폰 폭에 넉넉히 들어가는 수로 정했다.
         * 동마다 새로고침 때 날씨 API를 부르니 서버 부담도 이 수로 묶인다
         */
        const val MAX_SAVED: Int = 10
    }
}

/** 저장한 동이 [limit]개라 더 저장할 수 없다 (#293) */
class SavedBjdLimitExceededException(val limit: Int) :
    Exception("저장한 동이 ${limit}개라 더 저장할 수 없다")

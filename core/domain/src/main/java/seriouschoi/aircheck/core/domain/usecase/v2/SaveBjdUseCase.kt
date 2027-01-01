package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import javax.inject.Inject

/**
 * 법정동 저장 UseCase. (#228)
 *
 * 저장한 동은 [MAX_SAVED]개까지다 (#293). 넘으면 어떻게 실패하는지는 [SavedBjdRepository.save]에 있다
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
        // 개수 확인과 저장은 한 트랜잭션이어야 사이에 다른 저장이 끼지 않는다. 그래서 숫자만 넘긴다
        return repository.save(
            SavedBjd(
                code = code,
                doName = doName,
                sigunguName = sigunguName,
                dongName = dongName,
                lat = lat,
                lng = lng,
            ),
            limit = MAX_SAVED,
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

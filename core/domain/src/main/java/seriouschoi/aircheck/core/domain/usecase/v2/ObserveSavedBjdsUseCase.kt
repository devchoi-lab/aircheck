package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.flow.Flow
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import javax.inject.Inject

/** 저장한 법정동 목록 관찰 UseCase. 저장·삭제하면 새 목록이 온다 (#235) */
class ObserveSavedBjdsUseCase @Inject constructor(
    private val repository: SavedBjdRepository,
) {
    operator fun invoke(): Flow<List<SavedBjd>> = repository.observeAll()
}

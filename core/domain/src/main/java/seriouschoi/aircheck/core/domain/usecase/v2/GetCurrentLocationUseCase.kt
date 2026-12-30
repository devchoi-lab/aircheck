package seriouschoi.aircheck.core.domain.usecase.v2

import seriouschoi.aircheck.core.domain.model.Coordinate
import seriouschoi.aircheck.core.domain.repository.CurrentLocationRepository
import javax.inject.Inject

/** 기기의 현재 위치 조회 UseCase. 현재 위치 날씨를 보여 줄 때 쓴다 (#256) */
class GetCurrentLocationUseCase @Inject constructor(
    private val repository: CurrentLocationRepository,
) {
    suspend operator fun invoke(): Result<Coordinate> = repository.current()
}

package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.Coordinate

/**
 * 기기의 현재 위치를 한 번 읽는다 (Port). (#256)
 *
 * 권한은 다루지 않는다. 권한 요청은 화면의 `PermissionGate`가 맡는다.
 * 권한이 없거나 위치를 못 얻으면 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 */
interface CurrentLocationRepository {
    suspend fun current(): Result<Coordinate>
}

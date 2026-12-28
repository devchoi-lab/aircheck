package seriouschoi.aircheck.core.savedbjd

import seriouschoi.aircheck.core.database.SavedBjdEntity
import seriouschoi.aircheck.core.database.SavedBjdInfo
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd

internal fun SavedBjd.toInfo(): SavedBjdInfo = SavedBjdInfo(
    code = code,
    doName = doName,
    sigunguName = sigunguName,
    dongName = dongName,
    lat = lat,
    lng = lng,
)

/** 순서는 목록 안의 자리로 드러나서 도메인에는 넘기지 않는다 */
internal fun SavedBjdEntity.toDomain(): SavedBjd = SavedBjd(
    code = code,
    doName = doName,
    sigunguName = sigunguName,
    dongName = dongName,
    lat = lat,
    lng = lng,
)

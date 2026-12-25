package seriouschoi.aircheck.core.bjdapi

import seriouschoi.aircheck.core.bjdapi.dto.BjdAreaDto
import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea

/* `/bjd/search` DTO → 도메인 변환 */

internal fun BjdAreaDto.toDomain() = BjdArea(
    code = code,
    doName = doName,
    sigunguName = sigunguName,
    dongName = dongName,
    lat = lat,
    lng = lng,
)

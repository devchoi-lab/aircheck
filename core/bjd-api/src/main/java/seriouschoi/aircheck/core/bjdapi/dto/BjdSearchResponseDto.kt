package seriouschoi.aircheck.core.bjdapi.dto

import kotlinx.serialization.Serializable

/** `/api/v1/bjd/search` JSON 그대로 */
@Serializable
data class BjdSearchResponseDto(
    val results: List<BjdAreaDto>,
)

@Serializable
data class BjdAreaDto(
    /** 법정동 코드 (10자리) */
    val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

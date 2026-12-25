package seriouschoi.aircheck.core.domain.model.v2.location

/**
 * 법정동 (읍면동 단위). 서버 법정동 검색 결과 (#223)
 *
 * @param code 법정동 코드 (10자리). 서버와 같은 코드라 저장해 두고 다시 쓸 수 있다.
 * @param lat 법정동 중심 위도
 * @param lng 법정동 중심 경도
 */
data class BjdArea(
    val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

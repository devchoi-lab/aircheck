package seriouschoi.aircheck.core.domain.model.v2.location

/**
 * 사용자가 저장한 법정동 (#228)
 *
 * - 지금은 [BjdArea]와 값이 같다. 검색 결과와 저장한 것은 따로 바뀌므로 타입을 나눈다
 * - 이름은 한 줄로 합치지 않고 나눠 둔다. 어떻게 보일지는 화면이 정한다 (#237)
 *
 * @param code 법정동 코드 (10자리). 같은 동을 두 번 저장했는지 이 값으로 가린다 (교동만 18곳)
 * @param doName 시도 이름 (예: 서울특별시)
 * @param sigunguName 시군구 이름 (예: 강남구)
 * @param dongName 읍면동 이름 (예: 역삼동)
 * @param lat 법정동 중심 위도
 * @param lng 법정동 중심 경도
 */
data class SavedBjd(
    val code: String,
    val doName: String,
    val sigunguName: String,
    val dongName: String,
    val lat: Double,
    val lng: Double,
)

package seriouschoi.aircheck.core.domain.model.v2.location

/**
 * 사용자가 저장한 법정동 (#228)
 *
 * [BjdArea]를 그대로 쓰지 않는 건, 저장하는 화면(미리보기)에 시도·시군구 이름이 없어서다.
 * 저장에 꼭 필요한 값만 담는다.
 *
 * @param code 법정동 코드 (10자리). 같은 동을 두 번 저장했는지 이 값으로 가린다 (교동만 18곳)
 * @param name 화면에 보여 줄 동 이름
 * @param lat 법정동 중심 위도
 * @param lng 법정동 중심 경도
 */
data class SavedBjd(
    val code: String,
    val name: String,
    val lat: Double,
    val lng: Double,
)

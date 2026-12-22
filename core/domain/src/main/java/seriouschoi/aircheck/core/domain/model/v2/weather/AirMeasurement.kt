package seriouschoi.aircheck.core.domain.model.v2.weather

/**
 * 물질 하나의 농도와 등급. 값이 없으면 null
 *
 * @param value 농도. 단위는 [AirPollutant] 참고
 * @param grade 에어코리아 1시간 등급 (1~4, 클수록 나쁨).
 *   범위 밖이면 만들 때 실패한다. 서버 응답을 읽는 곳에서 걸러져 조회 실패가 된다
 */
data class AirMeasurement(
    val pollutant: AirPollutant,
    val value: Double?,
    val grade: Int?,
) {
    init {
        require(grade == null || grade in 1..4) { "공기질 등급이 1~4가 아님: $grade" }
    }
}

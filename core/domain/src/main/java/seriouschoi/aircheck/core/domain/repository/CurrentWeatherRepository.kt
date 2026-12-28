package seriouschoi.aircheck.core.domain.repository

import seriouschoi.aircheck.core.domain.model.v2.weather.CurrentWeather

/**
 * 현재 날씨 조회 (Port). 하늘 상태와 기온만 받는다 (#243)
 *
 * 실패(네트워크 오류, 응답 형식 불일치 등)는 [Result.failure]로 돌려준다. 코루틴 취소는 그대로 던진다.
 */
interface CurrentWeatherRepository {
    suspend fun fetch(lat: Double, lng: Double): Result<CurrentWeather>
}

package seriouschoi.aircheck.core.weatherapi

import retrofit2.http.GET
import retrofit2.http.Query
import seriouschoi.aircheck.core.weatherapi.dto.WeatherSummaryDto

/** aircheck-server 날씨 API (#161 이후 구조) */
interface WeatherApi {

    /** 날씨 화면에 필요한 현재·시간별·일별 날씨와 공기질 */
    @GET("api/v1/weather/summary")
    suspend fun getWeatherSummary(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
    ): WeatherSummaryDto
}

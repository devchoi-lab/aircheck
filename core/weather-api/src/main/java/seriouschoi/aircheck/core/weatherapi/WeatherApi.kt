package seriouschoi.aircheck.core.weatherapi

import retrofit2.http.GET
import retrofit2.http.Query
import seriouschoi.aircheck.core.weatherapi.dto.AirQualityDto
import seriouschoi.aircheck.core.weatherapi.dto.KmaWeatherDto

/** aircheck-server 날씨 API (#161 이후 구조) */
interface WeatherApi {

    /** 현재 날씨 + 단기·중기 예보 */
    @GET("api/v1/weather/forecast")
    suspend fun getForecast(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
    ): KmaWeatherDto

    /** 대기질 */
    @GET("api/v1/weather/air")
    suspend fun getAirQuality(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
    ): AirQualityDto
}

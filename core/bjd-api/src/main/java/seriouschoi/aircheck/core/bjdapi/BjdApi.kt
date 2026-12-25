package seriouschoi.aircheck.core.bjdapi

import retrofit2.http.GET
import retrofit2.http.Query
import seriouschoi.aircheck.core.bjdapi.dto.BjdSearchResponseDto

/** aircheck-server 법정동 API */
interface BjdApi {

    /** 검색어가 들어 있는 읍면동 (서버 #216). 빈 검색어나 30자를 넘는 검색어는 400 */
    @GET("api/v1/bjd/search")
    suspend fun search(@Query("query") query: String): BjdSearchResponseDto
}

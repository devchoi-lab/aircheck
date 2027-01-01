package seriouschoi.aircheck.core.network.api

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

// ── 버전 체크 API 모델 ──────────────────────────────────────────────────────
@Serializable
data class VersionCheckResponse(
    val needUpdate: Boolean = false,
    val updateUrl: String? = null,
)

// ── Retrofit API 인터페이스 ─────────────────────────────────────────────────

interface AircheckApi {

    @GET("api/v1/app/version")
    suspend fun checkVersion(
        @Query("osType") osType: String = "android",
        @Query("versionCode") versionCode: Int,
    ): VersionCheckResponse
}

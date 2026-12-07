package seriouschoi.aircheck.config

import seriouschoi.aircheck.core.config.ApiConfig
import javax.inject.Inject
import javax.inject.Singleton

/** dev 서버 API 설정. dev flavor에서만 컴파일된다 */
@Singleton
class DevApiConfig @Inject constructor() : ApiConfig {
    override val baseUrl: String = "https://dev-api.todaygonggi.com/"
    override val timeoutMs: Long = 30_000L
    override val connectTimeoutMs: Long = 10_000L
}

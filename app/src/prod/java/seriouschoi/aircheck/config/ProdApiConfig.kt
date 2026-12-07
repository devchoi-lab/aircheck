package seriouschoi.aircheck.config

import seriouschoi.aircheck.core.config.ApiConfig
import javax.inject.Inject
import javax.inject.Singleton

/** 운영 서버 API 설정. prod flavor에서만 컴파일된다 */
@Singleton
class ProdApiConfig @Inject constructor() : ApiConfig {
    override val baseUrl: String = "https://api.todaygonggi.com/"
    override val timeoutMs: Long = 30_000L
    override val connectTimeoutMs: Long = 10_000L
}

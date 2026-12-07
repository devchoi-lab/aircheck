package seriouschoi.aircheck.core.config

import javax.inject.Inject
import javax.inject.Singleton

/**
 * 프로덕션 API 설정
 */
@Singleton
class ProdApiConfig @Inject constructor() : ApiConfig {
    // TODO(#192): 환경 분리 전까지 임시로 dev 서버를 본다. 출시 전에 https://api.todaygonggi.com/ 로 되돌려야 한다
    override val baseUrl: String = "https://dev-api.todaygonggi.com/"
    override val timeoutMs: Long = 30_000L
    override val connectTimeoutMs: Long = 10_000L
}

package seriouschoi.aircheck.core.config

/**
 * API 설정 인터페이스
 * 
 * 구현체와 바인딩은 앱 모듈의 flavor별 소스(app/src/dev, app/src/prod)에 둔다
 */
interface ApiConfig {
    /** API 베이스 URL */
    val baseUrl: String
    
    /** HTTP 타임아웃 (밀리초) */
    val timeoutMs: Long
    
    /** 연결 타임아웃 (밀리초) */
    val connectTimeoutMs: Long
}

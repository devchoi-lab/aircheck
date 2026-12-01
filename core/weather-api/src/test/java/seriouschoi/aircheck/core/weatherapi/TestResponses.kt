package seriouschoi.aircheck.core.weatherapi

import kotlinx.serialization.json.Json

/** 테스트용 서버 응답 (`src/test/resources/response/`) */
internal object TestResponses {

    /** NetworkModule과 같은 설정 */
    val json = Json { ignoreUnknownKeys = true }

    fun read(name: String): String =
        requireNotNull(javaClass.classLoader?.getResource("response/$name")) { "테스트 응답 없음: $name" }
            .readText()
}

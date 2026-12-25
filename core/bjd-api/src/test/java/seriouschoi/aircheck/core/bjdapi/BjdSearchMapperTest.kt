package seriouschoi.aircheck.core.bjdapi

import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import seriouschoi.aircheck.core.bjdapi.dto.BjdSearchResponseDto
import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea

/** `/bjd/search` 응답 JSON → 도메인 모델 계약 */
class BjdSearchMapperTest {

    /** NetworkModule과 같은 설정 */
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `BjdArea의 code, doName, sigunguName, dongName, lat, lng를 읽는다`() {
        val body = requireNotNull(javaClass.classLoader?.getResource("response/bjd-search.json"))
            .readText()

        val areas = json.decodeFromString<BjdSearchResponseDto>(body).results.map { it.toDomain() }

        assertEquals(
            listOf(BjdArea("1168010100", "서울특별시", "강남구", "역삼동", 37.4953667, 127.0330654)),
            areas,
        )
    }
}

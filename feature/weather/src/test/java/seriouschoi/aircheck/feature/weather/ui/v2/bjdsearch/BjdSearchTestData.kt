package seriouschoi.aircheck.feature.weather.ui.v2.bjdsearch

import kotlinx.coroutines.delay
import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea
import seriouschoi.aircheck.core.domain.repository.BjdRepository

internal val YEOKSAM = BjdArea("1168010100", "서울특별시", "강남구", "역삼동", 37.4953, 127.0330)
internal val YEOKSAM_ITEM = BjdAreaItem("1168010100", "역삼동", "서울특별시 강남구")

/** 받은 검색어를 기록하고, [delayMs]만큼 기다렸다가 [response]를 돌려준다 */
internal class FakeBjdRepository : BjdRepository {
    val queries = mutableListOf<String>()
    var delayMs = 0L
    var response: (String) -> Result<List<BjdArea>> = { Result.success(listOf(YEOKSAM)) }

    override suspend fun search(query: String): Result<List<BjdArea>> {
        queries += query
        delay(delayMs)
        return response(query)
    }
}

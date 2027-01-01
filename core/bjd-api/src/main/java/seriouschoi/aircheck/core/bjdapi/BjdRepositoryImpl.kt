package seriouschoi.aircheck.core.bjdapi

import seriouschoi.aircheck.core.domain.model.v2.location.BjdArea
import seriouschoi.aircheck.core.domain.repository.BjdRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BjdRepositoryImpl @Inject constructor(
    private val api: BjdApi,
) : BjdRepository {
    override suspend fun search(query: String): Result<List<BjdArea>> =
        suspendRunCatching { api.search(query).results.map { it.toDomain() } }
}

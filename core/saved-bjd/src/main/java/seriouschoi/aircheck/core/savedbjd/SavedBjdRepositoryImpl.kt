package seriouschoi.aircheck.core.savedbjd

import seriouschoi.aircheck.core.database.SavedBjdDao
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

/** [SavedBjdRepository]를 Room(:core:database)으로 구현한다 (#228) */
@Singleton
class SavedBjdRepositoryImpl @Inject constructor(
    private val dao: SavedBjdDao,
) : SavedBjdRepository {
    override suspend fun save(bjd: SavedBjd): Result<Unit> =
        suspendRunCatching { dao.upsert(bjd.toEntity()) }
}

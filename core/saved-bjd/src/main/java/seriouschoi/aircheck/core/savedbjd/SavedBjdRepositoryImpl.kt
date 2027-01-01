package seriouschoi.aircheck.core.savedbjd

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import seriouschoi.aircheck.core.database.SavedBjdDao
import seriouschoi.aircheck.core.database.SavedBjdFullException
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdLimitExceededException
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository
import seriouschoi.aircheck.core.domain.util.suspendRunCatching
import javax.inject.Inject
import javax.inject.Singleton

/** [SavedBjdRepository]를 Room(:core:database)으로 구현한다 (#228) */
@Singleton
class SavedBjdRepositoryImpl @Inject constructor(
    private val dao: SavedBjdDao,
) : SavedBjdRepository {
    override suspend fun save(bjd: SavedBjd, limit: Int): Result<Unit> =
        suspendRunCatching {
            try {
                dao.save(bjd.toInfo(), limit)
            } catch (e: SavedBjdFullException) {
                throw SavedBjdLimitExceededException(e.limit)
            }
        }

    override fun observeAll(): Flow<List<SavedBjd>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun delete(code: String): Result<Unit> =
        suspendRunCatching { dao.delete(code) }

    override suspend fun reorder(codes: List<String>): Result<Unit> =
        suspendRunCatching { dao.reorder(codes) }
}

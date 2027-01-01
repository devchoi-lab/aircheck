package seriouschoi.aircheck.core.domain.usecase.v2

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import seriouschoi.aircheck.core.domain.model.v2.location.SavedBjd
import seriouschoi.aircheck.core.domain.repository.SavedBjdRepository

/** 저장 개수 제한 계약 (#293) */
class SaveBjdUseCaseTest {

    private val full: List<SavedBjd> = List(SaveBjdUseCase.MAX_SAVED) { bjd("code-$it") }

    @Test
    fun `한도에 닿으면 새 동은 저장하지 않고 실패한다`() = runTest {
        val repository = FakeRepository(full)

        val result = SaveBjdUseCase(repository).save("new-code")

        assertTrue(result.exceptionOrNull() is SavedBjdLimitExceededException)
        assertEquals(SaveBjdUseCase.MAX_SAVED, repository.list.value.size)
    }

    @Test
    fun `한도에 닿아도 이미 있는 동은 다시 저장된다`() = runTest {
        val repository = FakeRepository(full)

        val result = SaveBjdUseCase(repository).save("code-0")

        assertTrue(result.isSuccess)
    }

    private suspend fun SaveBjdUseCase.save(code: String): Result<Unit> = invoke(
        code = code,
        doName = "서울특별시",
        sigunguName = "중구",
        dongName = "명동",
        lat = 0.0,
        lng = 0.0,
    )

    private fun bjd(code: String) = SavedBjd(code, "서울특별시", "중구", "명동", 0.0, 0.0)

    /** 같은 코드는 덮어쓰고, 새 코드는 끝에 붙인다 */
    private class FakeRepository(initial: List<SavedBjd>) : SavedBjdRepository {
        val list = MutableStateFlow(initial)

        override suspend fun save(bjd: SavedBjd): Result<Unit> {
            val current = list.value
            list.value = if (current.any { it.code == bjd.code }) {
                current.map { if (it.code == bjd.code) bjd else it }
            } else {
                current + bjd
            }
            return Result.success(Unit)
        }

        override fun observeAll(): Flow<List<SavedBjd>> = list

        override suspend fun delete(code: String): Result<Unit> = error("안 씀")

        override suspend fun reorder(codes: List<String>): Result<Unit> = error("안 씀")
    }
}

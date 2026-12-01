package seriouschoi.aircheck.core.domain.util

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class SuspendRunCatchingTest {

    @Test
    fun `일반 예외는 Result failure로 담는다`() {
        val result = suspendRunCatching { throw IOException("network") }

        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test(expected = CancellationException::class)
    fun `코루틴 취소는 삼키지 않고 다시 던진다`() {
        suspendRunCatching { throw CancellationException("cancelled") }
    }
}

package seriouschoi.aircheck.core.domain.util

import kotlin.coroutines.cancellation.CancellationException

/**
 * 코루틴용 runCatching. 실패는 [Result.failure]로 담고, 코루틴 취소는 다시 던진다.
 *
 * 표준 [runCatching]은 [CancellationException]까지 잡아서, 취소된 코루틴이 멈추지 않고 계속 진행된다.
 * kotlinx.coroutines에 대체 함수가 없어 직접 둔다 (Kotlin/kotlinx.coroutines#1814).
 */
inline fun <T> suspendRunCatching(block: () -> T): Result<T> =
    try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

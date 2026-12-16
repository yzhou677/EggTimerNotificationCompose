package com.example.android.eggtimernotificationcompose.util

import com.example.android.eggtimernotificationcompose.di.TimerClock
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.coroutines.resume

/**
 * Test clock: advance time explicitly instead of Thread.sleep.
 * Pending [delay] calls resume when [advanceBy] moves now past their deadline.
 */
class ControllableTimerClock(
    @Volatile private var nowMillis: Long = 1_000_000L
) : TimerClock {

    private data class Waiter(val resumeAt: Long, val cont: kotlin.coroutines.Continuation<Unit>)

    private val waiters = CopyOnWriteArrayList<Waiter>()

    /** Invoked on the delaying coroutine after it has registered a waiter. */
    @Volatile
    var onDelayRegistered: (() -> Unit)? = null

    override fun currentTimeMillis(): Long = nowMillis

    override suspend fun delay(millis: Long) {
        val resumeAt = nowMillis + millis
        if (nowMillis >= resumeAt) return
        suspendCancellableCoroutine { cont ->
            val waiter = Waiter(resumeAt, cont)
            waiters.add(waiter)
            cont.invokeOnCancellation { waiters.remove(waiter) }
            onDelayRegistered?.invoke()
            if (nowMillis >= resumeAt) {
                waiters.remove(waiter)
                if (cont.isActive) {
                    cont.resume(Unit)
                }
            }
        }
    }

    fun advanceBy(millis: Long) {
        nowMillis += millis
        val ready = waiters.filter { nowMillis >= it.resumeAt }
        ready.forEach { waiter ->
            waiters.remove(waiter)
            waiter.cont.resume(Unit)
        }
    }
}

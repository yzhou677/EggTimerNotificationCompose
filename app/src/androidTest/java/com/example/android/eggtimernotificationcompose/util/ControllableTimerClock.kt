package com.example.android.eggtimernotificationcompose.util

import android.os.Handler
import android.os.Looper
import com.example.android.eggtimernotificationcompose.di.TimerClock
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.coroutines.Continuation
import kotlin.coroutines.resume

/**
 * Test clock: advance time explicitly instead of Thread.sleep / wall-clock waits.
 * Pending [delay] calls resume when [advanceBy] moves now past their deadline.
 */
class ControllableTimerClock(
    initialNowMillis: Long = DEFAULT_NOW_MS
) : TimerClock {

    private data class Waiter(val resumeAt: Long, val cont: Continuation<Unit>)

    private val waiters = CopyOnWriteArrayList<Waiter>()
    private val mainHandler = Handler(Looper.getMainLooper())

    @Volatile
    private var nowMillis: Long = initialNowMillis

    /** Invoked on the delaying coroutine after it has registered a waiter. */
    @Volatile
    var onDelayRegistered: (() -> Unit)? = null

    override fun currentTimeMillis(): Long = nowMillis

    fun hasPendingDelays(): Boolean = waiters.isNotEmpty()

    fun reset(nowMillis: Long = DEFAULT_NOW_MS) {
        this.nowMillis = nowMillis
        val pending = waiters.toList()
        waiters.clear()
        pending.forEach { resumeOnMain(it.cont) }
    }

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
                    resumeOnMain(cont)
                }
            }
        }
    }

    fun advanceBy(millis: Long) {
        nowMillis += millis
        val ready = waiters.filter { nowMillis >= it.resumeAt }
        ready.forEach { waiter ->
            waiters.remove(waiter)
            resumeOnMain(waiter.cont)
        }
    }

    private fun resumeOnMain(cont: Continuation<Unit>) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runCatching { cont.resume(Unit) }
        } else {
            mainHandler.post { runCatching { cont.resume(Unit) } }
        }
    }

    companion object {
        const val DEFAULT_NOW_MS = 1_000_000L
    }
}

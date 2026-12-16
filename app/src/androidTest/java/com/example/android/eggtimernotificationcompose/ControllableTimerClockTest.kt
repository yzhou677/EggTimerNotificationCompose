package com.example.android.eggtimernotificationcompose

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.android.eggtimernotificationcompose.util.ControllableTimerClock
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Guards the fake clock used by UI tests so countdown can advance without Thread.sleep.
 */
@RunWith(AndroidJUnit4::class)
class ControllableTimerClockTest {

    @Test
    fun advanceBy_updatesCurrentTimeMillis() {
        val clock = ControllableTimerClock(initialNowMillis = 0L)
        clock.advanceBy(2_500L)
        assertEquals(2_500L, clock.currentTimeMillis())
    }

    @Test
    fun advanceBy_resumesPendingDelay() = runBlocking {
        val clock = ControllableTimerClock(initialNowMillis = 0L)
        val delayRegistered = CompletableDeferred<Unit>()
        val delayFinished = CompletableDeferred<Long>()
        clock.onDelayRegistered = { delayRegistered.complete(Unit) }

        launch(Dispatchers.Default) {
            clock.delay(1_000L)
            delayFinished.complete(clock.currentTimeMillis())
        }

        withTimeout(2_000L) {
            delayRegistered.await()
            assertTrue(clock.hasPendingDelays())
            clock.advanceBy(1_000L)
            assertEquals(1_000L, delayFinished.await())
            assertFalse(clock.hasPendingDelays())
        }
    }
}

package com.example.android.eggtimernotificationcompose.di

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Wall-clock + delay abstraction so UI tests can drive the countdown without Thread.sleep.
 */
interface TimerClock {
    fun currentTimeMillis(): Long

    suspend fun delay(millis: Long)
}

@Singleton
class SystemTimerClock @Inject constructor() : TimerClock {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()

    override suspend fun delay(millis: Long) {
        kotlinx.coroutines.delay(millis)
    }
}

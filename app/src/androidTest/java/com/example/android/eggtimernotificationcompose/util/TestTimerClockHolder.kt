package com.example.android.eggtimernotificationcompose.util

/**
 * Process-wide controllable clock so [ClearAppStateRule] can reset it before Activity launch,
 * and Hilt can inject the same instance into ViewModel + tests.
 */
object TestTimerClockHolder {
    val clock: ControllableTimerClock = ControllableTimerClock()

    fun reset() {
        clock.reset(ControllableTimerClock.DEFAULT_NOW_MS)
        clock.onDelayRegistered = null
    }
}

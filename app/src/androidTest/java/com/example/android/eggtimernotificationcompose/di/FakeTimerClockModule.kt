package com.example.android.eggtimernotificationcompose.di

import com.example.android.eggtimernotificationcompose.util.ControllableTimerClock
import com.example.android.eggtimernotificationcompose.util.TestTimerClockHolder
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/**
 * Replaces production [TimerClockModule] so instrumentation tests drive time with
 * [ControllableTimerClock] instead of wall-clock waits.
 */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [TimerClockModule::class]
)
object FakeTimerClockModule {

    @Provides
    @Singleton
    fun provideControllableTimerClock(): ControllableTimerClock = TestTimerClockHolder.clock

    @Provides
    @Singleton
    fun provideTimerClock(clock: ControllableTimerClock): TimerClock = clock
}

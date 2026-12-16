package com.example.android.eggtimernotificationcompose.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Isolated so androidTest can replace it with [TestInstallIn] + ControllableTimerClock.
 */
@Module
@InstallIn(SingletonComponent::class)
object TimerClockModule {

    @Provides
    @Singleton
    fun provideTimerClock(clock: SystemTimerClock): TimerClock = clock
}

package com.example.android.eggtimernotificationcompose

import dagger.hilt.android.testing.CustomTestApplication

/**
 * Generates EggTimerHiltTestApp_Application which extends [EggTimerBaseApplication]
 * so debug/test Firebase Performance disable still runs under Hilt tests.
 */
@CustomTestApplication(EggTimerBaseApplication::class)
interface EggTimerHiltTestApp

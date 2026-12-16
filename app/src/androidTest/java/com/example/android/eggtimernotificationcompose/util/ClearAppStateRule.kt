package com.example.android.eggtimernotificationcompose.util

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Clears timer prefs / DB and resets the fake clock before each test so MainActivity
 * launches at the default start value. Must run before createAndroidComposeRule.
 */
class ClearAppStateRule : TestWatcher() {
    override fun starting(description: Description) {
        TestTimerClockHolder.reset()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("LastEffectiveTimerSelection", 0).edit().clear().commit()
        context.getSharedPreferences("CustomTimerPrefs", 0).edit().clear().commit()
        context.deleteDatabase("timer-db")
    }
}

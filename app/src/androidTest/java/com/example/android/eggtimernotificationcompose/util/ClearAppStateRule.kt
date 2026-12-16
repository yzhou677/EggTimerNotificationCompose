package com.example.android.eggtimernotificationcompose.util

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/**
 * Clears timer prefs / DB before each test so MainActivity launches at the default start value.
 * Must run before [androidx.compose.ui.test.junit4.createAndroidComposeRule].
 */
class ClearAppStateRule : TestWatcher() {
    override fun starting(description: Description) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("LastEffectiveTimerSelection", 0).edit().clear().commit()
        context.getSharedPreferences("CustomTimerPrefs", 0).edit().clear().commit()
        context.deleteDatabase("timer-db")
    }
}

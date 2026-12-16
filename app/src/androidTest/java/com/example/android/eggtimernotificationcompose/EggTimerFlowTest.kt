package com.example.android.eggtimernotificationcompose

import android.Manifest
import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.filters.LargeTest
import androidx.test.rule.GrantPermissionRule
import com.example.android.eggtimernotificationcompose.util.ClearAppStateRule
import com.example.android.eggtimernotificationcompose.util.ControllableTimerClock
import com.example.android.eggtimernotificationcompose.util.EggTimerTestTags
import com.example.android.eggtimernotificationcompose.util.timerDisplayText
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runners.model.Statement
import javax.inject.Inject

/**
 * Instrumentation tests for the main egg-timer user flows.
 *
 * UI note: start / stop is a Material Switch (not separate Start / Pause / Reset buttons).
 * Stop cancels the alarm and restores the selected starting duration.
 *
 * Timing: Hilt replaces [com.example.android.eggtimernotificationcompose.di.TimerClockModule]
 * with [ControllableTimerClock]; countdown tests advance the fake clock — no Thread.sleep.
 *
 * Network: product/recipe lists use Firebase Firestore (no OkHttp), so MockWebServer N/A.
 */
@HiltAndroidTest
@LargeTest
class EggTimerFlowTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    // POST_NOTIFICATIONS exists only on API 33+; granting it on API 30 crashes GrantPermissionRule.
    @get:Rule(order = 1)
    val grantPermissionRule: TestRule =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            TestRule { base, _ ->
                object : Statement() {
                    override fun evaluate() = base.evaluate()
                }
            }
        }

    @get:Rule(order = 2)
    val clearAppStateRule = ClearAppStateRule()

    @get:Rule(order = 3)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var timerClock: ControllableTimerClock

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun appLaunches_showsTimerAtStartingValue() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(EggTimerTestTags.TIMER_DISPLAY).assertIsDisplayed()
        // Debug builds prepend a 10s test duration at index 0.
        assertEquals(DEBUG_START_DISPLAY, composeRule.timerDisplayText())
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOff()
    }

    @Test
    fun startStopSwitch_startsCountdown() {
        composeRule.waitForIdle()
        val before = composeRule.timerDisplayText()
        assertEquals(DEBUG_START_DISPLAY, before)

        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOn()

        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            timerClock.hasPendingDelays()
        }
        timerClock.advanceBy(COUNTDOWN_TICK_MS)
        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            composeRule.timerDisplayText() != before
        }

        val after = composeRule.timerDisplayText()
        assertNotEquals(before, after)
        assertTrue(
            "Expected countdown below start value, was $after",
            parseDisplayToSeconds(after) < parseDisplayToSeconds(before)
        )
    }

    @Test
    fun startStopSwitch_offCancelsCountdownAndRestoresStartValue() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOn()

        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            timerClock.hasPendingDelays()
        }
        timerClock.advanceBy(COUNTDOWN_TICK_MS)
        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            timerClock.hasPendingDelays()
        }
        timerClock.advanceBy(COUNTDOWN_TICK_MS)
        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            composeRule.timerDisplayText() != DEBUG_START_DISPLAY
        }

        // Switch off cancels asynchronously (ViewModel coroutine) then restores start duration.
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.waitUntil(timeoutMillis = FAKE_CLOCK_TIMEOUT_MS) {
            composeRule.timerDisplayText() == DEBUG_START_DISPLAY
        }
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOff()
        assertEquals(DEBUG_START_DISPLAY, composeRule.timerDisplayText())

        // Advancing the fake clock must not change a cancelled timer display.
        timerClock.advanceBy(COUNTDOWN_TICK_MS * 3)
        composeRule.waitForIdle()
        assertEquals(DEBUG_START_DISPLAY, composeRule.timerDisplayText())
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOff()
    }

    @Test
    fun drawer_showsRecipeAndShop() {
        composeRule.waitForIdle()
        composeRule.onNodeWithContentDescription("Menu").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag(EggTimerTestTags.RECIPE_MENU_ITEM).assertIsDisplayed()
        composeRule.onNodeWithTag(EggTimerTestTags.SHOP_MENU_ITEM).assertIsDisplayed()
        composeRule.onNodeWithText("Recipe").assertIsDisplayed()
        composeRule.onNodeWithText("Shop").assertIsDisplayed()
    }

    private fun parseDisplayToSeconds(display: String): Long {
        val parts = display.split(":")
        require(parts.size == 2) { "Unexpected timer text: $display" }
        return parts[0].toLong() * 60 + parts[1].toLong()
    }

    companion object {
        private const val DEBUG_START_DISPLAY = "00:10"
        private const val COUNTDOWN_TICK_MS = 1_000L
        // Software-emulated devices are slow; keep waits generous without Thread.sleep.
        private const val FAKE_CLOCK_TIMEOUT_MS = 30_000L
    }
}

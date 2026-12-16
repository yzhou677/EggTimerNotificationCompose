package com.example.android.eggtimernotificationcompose

import android.Manifest
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.rule.GrantPermissionRule
import com.example.android.eggtimernotificationcompose.util.ClearAppStateRule
import com.example.android.eggtimernotificationcompose.util.ComposeTimerIdlingResource
import com.example.android.eggtimernotificationcompose.util.EggTimerTestTags
import com.example.android.eggtimernotificationcompose.util.timerDisplayText
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumentation tests for the main egg-timer user flows.
 *
 * UI note: start / stop is a Material Switch (not separate Start / Pause / Reset buttons).
 * Stop cancels the alarm and restores the selected starting duration (acts as pause+reset).
 *
 * Timing: production code uses injectable [com.example.android.eggtimernotificationcompose.di.TimerClock];
 * these tests use Compose waitUntil + [ComposeTimerIdlingResource] — no Thread.sleep.
 *
 * Network: product/recipe lists use Firebase Firestore (no OkHttp base URL), so MockWebServer
 * is not applicable for those screens.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class EggTimerFlowTest {

    @get:Rule(order = 0)
    val grantPermissionRule: GrantPermissionRule =
        GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS)

    @get:Rule(order = 1)
    val clearAppStateRule = ClearAppStateRule()

    @get:Rule(order = 2)
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val idlingResource = ComposeTimerIdlingResource()

    @Before
    fun setUp() {
        idlingResource.register()
    }

    @After
    fun tearDown() {
        idlingResource.unregister()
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
    fun startButton_startsTimer() {
        composeRule.waitForIdle()
        val before = composeRule.timerDisplayText()
        assertEquals(DEBUG_START_DISPLAY, before)

        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOn()

        composeRule.waitUntil(timeoutMillis = TIMER_CHANGE_TIMEOUT_MS) {
            idlingResource.busyDuring {
                composeRule.timerDisplayText() != before
            }
        }

        val after = composeRule.timerDisplayText()
        assertNotEquals(before, after)
        assertTrue(
            "Expected countdown below start value, was $after",
            parseDisplayToSeconds(after) < parseDisplayToSeconds(before)
        )
    }

    @Test
    fun pauseButton_stopsTimerChanging() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()

        composeRule.waitUntil(timeoutMillis = TIMER_CHANGE_TIMEOUT_MS) {
            composeRule.timerDisplayText() != DEBUG_START_DISPLAY
        }

        // Stop switch cancels the running countdown (app has no separate Pause control).
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOff()

        val stopped = composeRule.timerDisplayText()
        composeRule.waitForIdle()
        // Confirm the value is stable after cancel (no further countdown ticks).
        assertEquals(stopped, composeRule.timerDisplayText())
        assertEquals(DEBUG_START_DISPLAY, stopped)
    }

    @Test
    fun resetButton_returnsTimerToStartValue() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()

        composeRule.waitUntil(timeoutMillis = TIMER_CHANGE_TIMEOUT_MS) {
            composeRule.timerDisplayText() != DEBUG_START_DISPLAY
        }

        // Stop restores the selected start duration (reset behavior).
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).performClick()
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = STABILITY_TIMEOUT_MS) {
            composeRule.timerDisplayText() == DEBUG_START_DISPLAY
        }
        assertEquals(DEBUG_START_DISPLAY, composeRule.timerDisplayText())
        composeRule.onNodeWithTag(EggTimerTestTags.START_STOP_SWITCH).assertIsOff()
    }

    @Test
    fun menuButton_opensDrawerWithRecipeAndShop() {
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
        private const val TIMER_CHANGE_TIMEOUT_MS = 5_000L
        private const val STABILITY_TIMEOUT_MS = 2_000L
    }
}

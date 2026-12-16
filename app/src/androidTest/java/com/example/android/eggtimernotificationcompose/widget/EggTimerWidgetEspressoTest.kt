package com.example.android.eggtimernotificationcompose.widget

import android.Manifest
import android.content.Intent
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.Root
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.isDisplayingAtLeast
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.rule.GrantPermissionRule
import com.example.android.eggtimernotificationcompose.MainActivity
import com.example.android.eggtimernotificationcompose.R
import com.example.android.eggtimernotificationcompose.provider.EggTimerWidgetProvider
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.allOf
import org.hamcrest.TypeSafeMatcher
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

/**
 * Genuine Espresso tests for the XML home-screen App Widget.
 *
 * Approach: apply the same [RemoteViews] the provider builds into [WidgetHostActivity]
 * (Espresso cannot drive the launcher). No config Activity exists for this widget.
 * The widget is static preset buttons — ControllableTimerClock is not needed here.
 *
 * Click → deep link: PendingIntent starts [MainActivity] via AMS (not Espresso-Intents),
 * so we assert with Instrumentation ActivityMonitor. Hilt is required because MainActivity
 * is @AndroidEntryPoint.
 */
@HiltAndroidTest
@LargeTest
@RunWith(AndroidJUnit4::class)
class EggTimerWidgetEspressoTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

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

    private var scenario: ActivityScenario<WidgetHostActivity>? = null

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @After
    fun tearDown() {
        scenario?.close()
        scenario = null
    }

    @Test
    fun widgetLayout_showsTitleEggTimer() {
        launchWidgetHost()
        onView(withId(R.id.widget_title))
            .inRoot(readyRoot())
            .check(matches(isDisplayed()))
            .check(matches(withText(R.string.app_name)))
    }

    @Test
    fun widgetLayout_showsBackgroundImage() {
        launchWidgetHost()
        onView(withId(R.id.widget_background))
            .inRoot(readyRoot())
            .check(matches(isDisplayed()))
    }

    @Test
    fun widgetLayout_showsAllEggSoftnessButtons() {
        launchWidgetHost()
        val eggLevels = targetContext().resources.getStringArray(R.array.egg_array)

        assertTrue("egg_array should not be empty", eggLevels.isNotEmpty())
        eggLevels.forEach { level ->
            onView(withText(level))
                .inRoot(readyRoot())
                .check(matches(isDisplayed()))
        }
    }

    @Test
    fun startTimerIntent_usesDeepLinkForEachSoftnessLevel() {
        val context = targetContext()
        val eggLevels = context.resources.getStringArray(R.array.egg_array)

        eggLevels.forEach { level ->
            val intent = EggTimerWidgetProvider.startTimerIntent(context, level)
            assertEquals(Intent.ACTION_VIEW, intent.action)
            assertEquals(MainActivity::class.java.name, intent.component?.className)
            assertEquals(EggTimerWidgetProvider.startTimerUri(level), intent.data)
            assertTrue(
                "Expected SINGLE_TOP for $level",
                intent.flags and Intent.FLAG_ACTIVITY_SINGLE_TOP != 0
            )
            assertTrue(
                "Expected CLEAR_TOP for $level",
                intent.flags and Intent.FLAG_ACTIVITY_CLEAR_TOP != 0
            )
            assertEquals(level, intent.data?.getQueryParameter("softness_level"))
        }
    }

    @Test
    fun softBoiledButton_click_firesMainActivityDeepLink() {
        launchWidgetHost()
        assertButtonClickStartsDeepLink(
            softnessLevel = targetContext().resources.getStringArray(R.array.egg_array).first()
        )
    }

    @Test
    fun hardBoiledButton_click_firesMatchingSoftnessDeepLink() {
        launchWidgetHost()
        assertButtonClickStartsDeepLink(
            softnessLevel = targetContext().resources.getStringArray(R.array.egg_array).last()
        )
    }

    private fun launchWidgetHost() {
        scenario = ActivityScenario.launch(WidgetHostActivity::class.java)
    }

    private fun assertButtonClickStartsDeepLink(softnessLevel: String) {
        val expectedUri = EggTimerWidgetProvider.startTimerUri(softnessLevel)
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        // PendingIntent launches via AMS — cannot block like Instrumentation.startActivity.
        val monitor = instrumentation.addMonitor(
            MainActivity::class.java.name,
            null,
            /* block */ false
        )
        try {
            onView(allOf(withId(R.id.button_text), withText(softnessLevel)))
                .inRoot(readyRoot())
                .check(matches(isDisplayed()))
                // Motion-event click needs a focusable window; headless AVDs use
                // FLAG_NOT_FOCUSABLE so Espresso Root.isReady() passes. Call the
                // RemoteViews OnClickListener via performClick() instead.
                .perform(forceClick())

            val started = instrumentation.waitForMonitorWithTimeout(monitor, INTENT_TIMEOUT_MS)
            assertNotNull(
                "Expected MainActivity start from widget PendingIntent for $softnessLevel",
                started
            )
            val intent = started!!.intent
            assertEquals(Intent.ACTION_VIEW, intent.action)
            assertEquals(expectedUri, intent.data)
            assertEquals(softnessLevel, intent.data?.getQueryParameter("softness_level"))
            started.finish()
        } finally {
            instrumentation.removeMonitor(monitor)
        }
    }

    private fun targetContext() =
        InstrumentationRegistry.getInstrumentation().targetContext

    /**
     * Headless software emulators often never grant window focus.
     * Match a laid-out application window so Espresso can still use
     * onView / withId / perform / check against the hosted widget RemoteViews.
     */
    private fun readyRoot(): Matcher<Root> {
        return object : TypeSafeMatcher<Root>() {
            override fun describeTo(description: Description) {
                description.appendText("application window ready (focus not required)")
            }

            override fun matchesSafely(root: Root): Boolean {
                val params = root.windowLayoutParams.get() ?: return false
                if (params.type != WindowManager.LayoutParams.TYPE_BASE_APPLICATION) {
                    return false
                }
                val decor = root.decorView
                return decor.visibility == View.VISIBLE && !decor.isLayoutRequested
            }
        }
    }

    private fun forceClick(): ViewAction {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> = isDisplayingAtLeast(90)

            override fun getDescription(): String =
                "force click via View.performClick (PendingIntent OnClickListener)"

            override fun perform(uiController: UiController, view: View) {
                if (!view.performClick()) {
                    throw RuntimeException("performClick() returned false for $view")
                }
                uiController.loopMainThreadUntilIdle()
            }
        }
    }

    companion object {
        private const val INTENT_TIMEOUT_MS = 15_000L
    }
}

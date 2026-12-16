package com.example.android.eggtimernotificationcompose.util

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.espresso.IdlingRegistry
import androidx.test.espresso.idling.CountingIdlingResource

/**
 * Espresso IdlingResource helper for timer UI tests.
 * Pair with Compose [AndroidComposeTestRule.waitUntil] — never Thread.sleep.
 */
class ComposeTimerIdlingResource(
    private val name: String = "compose-timer"
) {
    private val resource = CountingIdlingResource(name)

    fun register() {
        IdlingRegistry.getInstance().register(resource)
    }

    fun unregister() {
        IdlingRegistry.getInstance().unregister(resource)
    }

    fun <R> busyDuring(block: () -> R): R {
        resource.increment()
        return try {
            block()
        } finally {
            if (!resource.isIdleNow) {
                resource.decrement()
            }
        }
    }
}

fun SemanticsNodeInteraction.readText(): String {
    val node = fetchSemanticsNode()
    val text = node.config.getOrElse(SemanticsProperties.Text) { emptyList() }
    if (text.isNotEmpty()) {
        return text.joinToString(separator = "") { it.text }
    }
    if (SemanticsProperties.EditableText in node.config) {
        return node.config[SemanticsProperties.EditableText].text
    }
    return ""
}

fun AndroidComposeTestRule<*, *>.timerDisplayText(): String {
    return onNodeWithTag(EggTimerTestTags.TIMER_DISPLAY, useUnmergedTree = true).readText()
}

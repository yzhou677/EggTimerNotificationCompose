package com.example.android.eggtimernotificationcompose.util

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onNodeWithTag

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

package com.example.android.eggtimernotificationcompose.widget

import android.app.Activity
import android.os.Bundle
import android.widget.FrameLayout
import com.example.android.eggtimernotificationcompose.provider.EggTimerWidgetProvider

/**
 * Test-only host that applies the real widget [RemoteViews] into an Activity.
 * Espresso cannot drive the launcher App Widget host, so this is the honest stand-in.
 *
 * Debug-only (not androidTest APK) so [androidx.test.core.app.ActivityScenario] launches it
 * in the app-under-test process.
 */
class WidgetHostActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = FrameLayout(this).also { setContentView(it) }
        val remoteViews = EggTimerWidgetProvider.buildWidgetRemoteViews(this)
        container.addView(remoteViews.apply(this, container))
    }
}

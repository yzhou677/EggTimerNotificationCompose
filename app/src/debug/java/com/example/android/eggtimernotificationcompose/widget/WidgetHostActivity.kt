package com.example.android.eggtimernotificationcompose.widget

import android.app.Activity
import android.os.Bundle
import android.widget.FrameLayout
import com.example.android.eggtimernotificationcompose.provider.EggTimerWidgetProvider

/**
 * Debug-only host Activity: applies real widget [RemoteViews] so Espresso can drive them.
 * Lives in the app process (not androidTest APK) because the launcher host cannot be automated.
 */
class WidgetHostActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = FrameLayout(this).also { setContentView(it) }
        val remoteViews = EggTimerWidgetProvider.buildWidgetRemoteViews(this)
        container.addView(remoteViews.apply(this, container))
    }
}

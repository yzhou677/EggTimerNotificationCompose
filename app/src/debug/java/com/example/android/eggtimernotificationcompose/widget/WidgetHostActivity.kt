package com.example.android.eggtimernotificationcompose.widget

import android.app.Activity
import android.app.KeyguardManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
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
        keepAwakeForEspresso()

        val container = FrameLayout(this).also { setContentView(it) }
        val remoteViews = EggTimerWidgetProvider.buildWidgetRemoteViews(this)
        container.addView(remoteViews.apply(this, container))
    }

    private fun keepAwakeForEspresso() {
        // FLAG_NOT_FOCUSABLE: Espresso Root.isReady() treats non-focusable windows as ready
        // without waiting for window focus (headless software emulators often never grant it).
        // Touches still reach the window (unlike FLAG_NOT_TOUCHABLE).
        window.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
            val keyguard = getSystemService(KeyguardManager::class.java)
            keyguard?.requestDismissKeyguard(this, null)
        }
    }
}

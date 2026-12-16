package com.example.android.eggtimernotificationcompose

import android.app.Application
import com.google.firebase.perf.FirebasePerformance

/**
 * Shared Application logic for production and Hilt instrumentation tests.
 * Kept free of [@HiltAndroidApp] so [@CustomTestApplication] can extend it.
 */
open class EggTimerBaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Avoid Firebase Performance crashing instrumentation runs with a local google-services.json.
        if (BuildConfig.IS_TESTING) {
            FirebasePerformance.getInstance().isPerformanceCollectionEnabled = false
        }
    }
}

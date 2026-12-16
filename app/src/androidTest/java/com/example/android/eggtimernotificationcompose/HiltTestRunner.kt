package com.example.android.eggtimernotificationcompose

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

/**
 * Instrumentation runner that installs the Hilt test Application generated from
 * [EggTimerHiltTestApp] (extends [EggTimerApplication]).
 */
class HiltTestRunner : AndroidJUnitRunner() {
    override fun newApplication(
        cl: ClassLoader?,
        className: String?,
        context: Context?
    ): Application {
        return super.newApplication(
            cl,
            EggTimerHiltTestApp_Application::class.java.name,
            context
        )
    }
}

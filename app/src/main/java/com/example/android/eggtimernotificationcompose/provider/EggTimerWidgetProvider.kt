package com.example.android.eggtimernotificationcompose.provider

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import androidx.annotation.VisibleForTesting
import com.example.android.eggtimernotificationcompose.MainActivity
import com.example.android.eggtimernotificationcompose.R

class EggTimerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
        appWidgetManager.updateAppWidget(appWidgetId, buildWidgetRemoteViews(context))
    }

    companion object {
        private const val START_TIMER_URI_PREFIX =
            "eggtimer://eggtimer.com/starteggtimer?softness_level="

        /**
         * Builds the home-screen widget [RemoteViews].
         * Extracted so instrumentation tests can apply the same tree in a host Activity
         * (Espresso cannot drive the launcher App Widget host).
         */
        @VisibleForTesting
        fun buildWidgetRemoteViews(context: Context): RemoteViews {
            val views = RemoteViews(context.packageName, R.layout.widget_eggtimer)
            views.setImageViewResource(R.id.widget_background, R.drawable.egg_notification)

            val eggArray = context.resources.getStringArray(R.array.egg_array)
            val containerId = R.id.button_container
            views.removeAllViews(containerId)

            eggArray.forEach { softnessLevel ->
                val button = RemoteViews(context.packageName, R.layout.widget_button)
                button.setTextViewText(R.id.button_text, softnessLevel)

                val requestCode = softnessLevel.hashCode() and 0x7fffffff
                val pendingIntent = PendingIntent.getActivity(
                    context,
                    requestCode,
                    startTimerIntent(context, softnessLevel),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                button.setOnClickPendingIntent(R.id.button_text, pendingIntent)
                views.addView(containerId, button)
            }
            return views
        }

        /** Deep-link Intent each softness button uses to open [MainActivity]. */
        @VisibleForTesting
        fun startTimerIntent(context: Context, softnessLevel: String): Intent {
            return Intent(context, MainActivity::class.java).apply {
                action = Intent.ACTION_VIEW
                data = Uri.parse("$START_TIMER_URI_PREFIX$softnessLevel")
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        }

        @VisibleForTesting
        fun startTimerUri(softnessLevel: String): Uri =
            Uri.parse("$START_TIMER_URI_PREFIX$softnessLevel")
    }
}
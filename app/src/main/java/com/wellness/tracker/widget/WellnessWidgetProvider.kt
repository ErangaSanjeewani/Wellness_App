package com.wellness.tracker.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.wellness.tracker.MainActivity
import com.wellness.tracker.R
import com.wellness.tracker.data.HabitManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class WellnessWidgetProvider : AppWidgetProvider() {

    companion object {
        private const val ACTION_UPDATE_WIDGET = "com.wellness.tracker.ACTION_UPDATE_WIDGET"

        /**
         * Trigger widget update from anywhere in the app
         */
        fun updateWidget(context: Context) {
            val intent = Intent(context, WellnessWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_WIDGET
            }
            context.sendBroadcast(intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update each widget instance
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        
        if (intent.action == ACTION_UPDATE_WIDGET) {
            // Update all widget instances
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, WellnessWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is removed
        super.onDisabled(context)
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        // Get habit data
        val habitManager = HabitManager.getInstance(context)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val today = dateFormat.format(Date())
        val habits = habitManager.getHabitsForDate(today)

        // Calculate progress
        val totalCount = habits.size
        val completedCount = habits.count { it.isCompleted }
        val progressPercentage = if (totalCount > 0) {
            (completedCount * 100) / totalCount
        } else {
            0
        }

        // Create RemoteViews
        val views = RemoteViews(context.packageName, R.layout.wellness_widget_layout)

        // Update widget views
        views.setTextViewText(R.id.widget_percentage, "$progressPercentage%")
        views.setTextViewText(
            R.id.widget_subtitle,
            "$completedCount/$totalCount habits completed"
        )
        
        // Update progress bar
        views.setProgressBar(R.id.widget_progress_bar, 100, progressPercentage, false)
        
        // Update motivational message based on progress
        val motivationText = when {
            progressPercentage == 100 -> context.getString(R.string.widget_perfect_day)
            progressPercentage >= 75 -> context.getString(R.string.widget_great_job)
            progressPercentage >= 50 -> context.getString(R.string.widget_keep_going)
            progressPercentage > 0 -> context.getString(R.string.widget_good_start)
            else -> context.getString(R.string.widget_start_today)
        }
        views.setTextViewText(R.id.widget_motivation, motivationText)

        // Set up click intent to open the app
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
        views.setOnClickPendingIntent(R.id.widget_percentage, pendingIntent)

        // Update the widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}

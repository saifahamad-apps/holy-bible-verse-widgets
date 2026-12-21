package com.holybibleversewidgets.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.holybibleversewidgets.app.data.AppPreferences
import com.holybibleversewidgets.app.widget.WidgetUpdater

/** Enqueues a one-time refresh of the home-screen widgets (verse only). */
private fun enqueueDailyWidgetRefresh(context: Context) {
    val request = OneTimeWorkRequestBuilder<DailyWidgetWorker>().build()
    WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
        "instant_daily_refresh",
        ExistingWorkPolicy.REPLACE,
        request
    )
}

class DailyReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val prefs = AppPreferences(context.applicationContext).state.value
        if (prefs.reminderEnabled) {
            NotificationHelper.showDailyVerseNotification(context.applicationContext, isTest = false)
            ReminderScheduler.scheduleDailyReminder(
                context.applicationContext,
                prefs.reminderHour,
                prefs.reminderMinute
            )
        }
    }
}

class MidnightUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        ReminderScheduler.scheduleMidnightWidgetUpdate(appContext)
        enqueueDailyWidgetRefresh(appContext)
    }
}

class BootAndTimeChangeReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val prefs = AppPreferences(appContext).state.value
        if (prefs.reminderEnabled) {
            ReminderScheduler.scheduleDailyReminder(appContext, prefs.reminderHour, prefs.reminderMinute)
        }
        ReminderScheduler.scheduleMidnightWidgetUpdate(appContext)
        enqueueDailyWidgetRefresh(appContext)
    }
}

class DailyWidgetWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        WidgetUpdater.updateAllWidgets(applicationContext)
        return Result.success()
    }
}

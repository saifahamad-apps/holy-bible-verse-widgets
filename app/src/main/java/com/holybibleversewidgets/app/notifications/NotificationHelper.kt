package com.holybibleversewidgets.app.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.holybibleversewidgets.app.MainActivity
import com.holybibleversewidgets.app.R
import com.holybibleversewidgets.app.data.VerseRepository

object NotificationHelper {

    const val CHANNEL_ID = "daily_verse_reminder_channel"
    private const val NOTIFICATION_ID_DAILY = 1001
    private const val NOTIFICATION_ID_TEST = 1002

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Bible Verse",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Daily Old Testament KJV Bible verse reminder"
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyVerseNotification(context: Context, isTest: Boolean = false): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val verse = VerseRepository.getVerseForDate()
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            if (isTest) NOTIFICATION_ID_TEST else NOTIFICATION_ID_DAILY,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isTest) {
            "Test Reminder • ${verse.reference}"
        } else {
            "Today's Verse • ${verse.reference}"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(verse.text)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("“${verse.text}”\n— ${verse.reference} (KJV)")
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(
            if (isTest) NOTIFICATION_ID_TEST else NOTIFICATION_ID_DAILY,
            notification
        )
        return true
    }
}

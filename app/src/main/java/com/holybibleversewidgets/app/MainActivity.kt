package com.holybibleversewidgets.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.holybibleversewidgets.app.notifications.NotificationHelper
import com.holybibleversewidgets.app.notifications.ReminderScheduler
import com.holybibleversewidgets.app.ui.HolyBibleAppRoot
import com.holybibleversewidgets.app.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferences = (application as HolyBibleApp).preferences

        // Render the UI immediately on the first frame so the app never opens to a black screen.
        setContent {
            HolyBibleAppRoot(preferences = preferences)

            // Defer all non-UI background work until after initial composition.
            LaunchedEffect(Unit) {
                withContext(Dispatchers.IO) {
                    // Safety net: a failure in background work (reminders,
                    // widget refresh) must never kill the app at launch.
                    runCatching {
                        preferences.recordDailyReading()
                        NotificationHelper.ensureChannel(applicationContext)
                        ReminderScheduler.scheduleMidnightWidgetUpdate(applicationContext)
                        val current = preferences.state.value
                        if (current.reminderEnabled) {
                            ReminderScheduler.scheduleDailyReminder(
                                applicationContext,
                                current.reminderHour,
                                current.reminderMinute
                            )
                        }
                        WidgetUpdater.updateAllWidgets(applicationContext)
                    }
                }
            }
        }
    }
}

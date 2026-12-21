package com.holybibleversewidgets.app.crash

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

/**
 * Global crash catcher.
 *
 * Installed FIRST in [com.holybibleversewidgets.app.HolyBibleApp.onCreate], before
 * anything else runs. If the app ever crashes again, this handler:
 *  1. writes the full stack trace to a file the user can find and send us, and
 *  2. opens [CrashReportActivity] (a plain Activity, no Compose, no theme
 *     dependency) showing the same report on screen.
 *
 * Everything here is wrapped in try/catch and never throws: a crashing crash
 * handler would hide the real error. If the report screen itself cannot be
 * shown, we fall back to the previous default handler so the system still
 * reports the crash normally.
 *
 * Report file (user-visible, no permission needed):
 *   /storage/emulated/0/Android/data/com.holybibleversewidgets.app/files/crash-report-<timestamp>.txt
 * Fallback copy (app-private):
 *   <filesDir>/crash-report-latest.txt
 */
object CrashCatcher {

    private const val TAG = "CrashCatcher"

    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    @Volatile
    private var handling = false

    /** Install the global handler. Safe to call once; extra calls are no-ops. */
    fun install(context: Context) {
        try {
            if (previousHandler != null) return
            previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                handleCrash(context.applicationContext, thread, throwable)
            }
        } catch (_: Throwable) {
            // Never let the catcher itself break startup.
        }
    }

    private fun handleCrash(context: Context, thread: Thread, throwable: Throwable) {
        // Guard against a crash loop (e.g. the crash screen itself crashing):
        // just let the previous handler deal with it.
        if (handling) {
            try {
                previousHandler?.uncaughtException(thread, throwable)
            } catch (_: Throwable) {
            }
            return
        }
        handling = true

        var reportText = ""
        var reportPath: String? = null
        try {
            val versionName = appVersionName(context)
            reportText = buildReportText(versionName, thread.name, throwable)
            Log.e(TAG, "Uncaught exception, report follows:\n$reportText")
            reportPath = writeReport(context, reportText)
        } catch (_: Throwable) {
        }

        try {
            val intent = Intent(context, CrashReportActivity::class.java).apply {
                putExtra(CrashReportActivity.EXTRA_REPORT_TEXT, reportText)
                putExtra(CrashReportActivity.EXTRA_REPORT_PATH, reportPath)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            // If the screen cannot be shown, the file is still on disk.
        }

        // The startActivity call above is a synchronous IPC, so the system has
        // already recorded the launch. Wait briefly, then kill this process;
        // the system restarts a fresh process to show the crash screen.
        try {
            Thread.sleep(600)
        } catch (_: Throwable) {
        }
        try {
            Process.killProcess(Process.myPid())
        } catch (_: Throwable) {
        }
        try {
            exitProcess(10)
        } catch (_: Throwable) {
        }
        // Last resort: hand the crash to the previous handler.
        try {
            previousHandler?.uncaughtException(thread, throwable)
        } catch (_: Throwable) {
        }
    }

    /** Full report text. Pure function (no Android calls except the values passed in), unit-tested. */
    fun buildReportText(versionName: String, threadName: String, throwable: Throwable): String {
        val whenStamp = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        } catch (_: Throwable) {
            "unknown time"
        }
        val device = try {
            "${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})"
        } catch (_: Throwable) {
            "unknown device"
        }
        return buildString {
            appendLine("Holy Bible Verse Widgets — crash report")
            appendLine("App version: $versionName")
            appendLine("Time: $whenStamp")
            appendLine("Device: $device")
            appendLine("Thread: $threadName")
            appendLine()
            append(stackTraceText(throwable))
        }
    }

    /** Full stack trace including every "Caused by" level. Pure function, unit-tested. */
    fun stackTraceText(throwable: Throwable): String {
        return try {
            val sw = StringWriter()
            throwable.printStackTrace(PrintWriter(sw))
            sw.toString()
        } catch (_: Throwable) {
            "${throwable.javaClass.name}: ${throwable.message}"
        }
    }

    /** "crash-report-20261128-163000.txt". Pure function, unit-tested. */
    fun reportFileName(now: Date = Date()): String {
        val stamp = try {
            SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(now)
        } catch (_: Throwable) {
            "unknown"
        }
        return "crash-report-$stamp.txt"
    }

    private fun appVersionName(context: Context): String {
        return try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "unknown"
        } catch (_: Throwable) {
            "unknown"
        }
    }

    /**
     * Writes the report to the app's external files dir (visible in the file
     * manager, no permission needed) and a "latest" copy to the private files
     * dir. Returns the user-visible path, or null if nothing could be written.
     */
    fun writeReport(context: Context, reportText: String): String? {
        val name = reportFileName()
        var visiblePath: String? = null
        try {
            val externalDir = context.getExternalFilesDir(null)
            if (externalDir != null) {
                val file = File(externalDir, name)
                file.writeText(reportText)
                visiblePath = file.absolutePath
            }
        } catch (_: Throwable) {
        }
        try {
            File(context.filesDir, "crash-report-latest.txt").writeText(reportText)
        } catch (_: Throwable) {
        }
        return visiblePath
    }
}

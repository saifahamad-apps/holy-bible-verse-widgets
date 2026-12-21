package com.holybibleversewidgets.app.crash

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Installs the crash handler EARLIER than [com.holybibleversewidgets.app.HolyBibleApp.onCreate].
 *
 * The v1.0.10-fixed test build proved the crash happens BEFORE Application.onCreate:
 * the splash logo shows, then the system "keeps stopping" dialog appears, and the
 * CrashReportActivity installed in Application.onCreate never appears. Content
 * providers are created before Application.onCreate, so this provider — declared
 * FIRST inside <application> in the manifest, ahead of
 * androidx.startup.InitializationProvider — installs [CrashCatcher] before any
 * startup initializer runs.
 *
 * Everything here is wrapped in try/catch and never throws: a crashing provider
 * would break startup itself. It also writes a tiny marker file so we can tell
 * afterwards whether providers ran at all:
 *   /storage/emulated/0/Android/data/com.holybibleversewidgets.app/files/catcher-provider-started.txt
 *
 * This provider does nothing else: it serves no data (query/insert/update/delete
 * are stubs) and is not exported.
 */
class CrashCatcherProvider : ContentProvider() {

    override fun onCreate(): Boolean {
        try {
            context?.let { CrashCatcher.install(it) }
        } catch (_: Throwable) {
            // Never let the catcher itself break startup.
        }
        try {
            context?.let { writeStartedMarker(it) }
        } catch (_: Throwable) {
            // The marker is diagnostic only; its failure changes nothing.
        }
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int = 0

    companion object {
        const val MARKER_FILE_NAME = "catcher-provider-started.txt"

        /** One line: "catcher-provider-started 2026-11-28 12:30:00". Pure function, unit-tested. */
        fun markerLine(now: Date = Date()): String {
            val stamp = try {
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(now)
            } catch (_: Throwable) {
                "unknown time"
            }
            return "catcher-provider-started $stamp"
        }

        /** Writes the marker file to the app's external files dir (visible in the file manager). */
        fun writeStartedMarker(context: Context) {
            try {
                val externalDir = context.getExternalFilesDir(null) ?: return
                File(externalDir, MARKER_FILE_NAME).writeText(markerLine() + "\n")
            } catch (_: Throwable) {
            }
        }
    }
}

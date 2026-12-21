package com.holybibleversewidgets.app.crash

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File

/**
 * Plain crash-report screen shown by [CrashCatcher] after an uncaught crash.
 *
 * Deliberately uses NO Compose, NO app theme and NO layout XML: it builds its
 * UI in code from plain framework widgets, so it can still open even when the
 * crash happened inside Compose / theming / the main UI. The user can copy or
 * share the report text, or find the file at the path shown on screen.
 */
class CrashReportActivity : Activity() {

    companion object {
        const val EXTRA_REPORT_TEXT = "report_text"
        const val EXTRA_REPORT_PATH = "report_path"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            buildUi()
        } catch (_: Throwable) {
            // Last-ditch fallback: a single TextView with whatever we have.
            try {
                val fallback = TextView(this).apply {
                    text = readReportText()
                    setPadding(32, 32, 32, 32)
                }
                setContentView(fallback)
            } catch (_: Throwable) {
                finish()
            }
        }
    }

    private fun readReportText(): String {
        val fromIntent = try {
            intent.getStringExtra(EXTRA_REPORT_TEXT)
        } catch (_: Throwable) {
            null
        }
        if (!fromIntent.isNullOrEmpty()) return fromIntent
        return try {
            val latest = File(filesDir, "crash-report-latest.txt")
            if (latest.exists()) latest.readText() else "No crash report found."
        } catch (_: Throwable) {
            "No crash report found."
        }
    }

    private fun readReportPath(): String {
        return try {
            intent.getStringExtra(EXTRA_REPORT_PATH) ?: ""
        } catch (_: Throwable) {
            ""
        }
    }

    private fun buildUi() {
        val reportText = readReportText()
        val reportPath = readReportPath()

        val dp = resources.displayMetrics.density
        fun dp(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(20))
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "App band ho gaya"
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(0x3B, 0x2F, 0x2F))
        }
        root.addView(title)

        val explain = TextView(this).apply {
            text = "Ye crash report hai. Ise hume bhej dein taaki hum app ko theek kar sakein. " +
                "Neeche Copy ya Share dabayein, ya file ko File Manager se bhej dein."
            textSize = 15f
            setTextColor(Color.rgb(0x5A, 0x4A, 0x3A))
            setPadding(0, dp(8), 0, dp(8))
        }
        root.addView(explain)

        if (reportPath.isNotEmpty()) {
            val pathView = TextView(this).apply {
                text = "File: $reportPath"
                textSize = 12f
                typeface = Typeface.MONOSPACE
                setTextColor(Color.rgb(0x7A, 0x5A, 0x2A))
                setPadding(0, 0, 0, dp(12))
            }
            root.addView(pathView)
        }

        val copyButton = Button(this).apply {
            text = "Copy Report"
            setOnClickListener {
                try {
                    val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("Crash report", reportText))
                    Toast.makeText(this@CrashReportActivity, "Copied — ab ise hume bhej dein", Toast.LENGTH_LONG).show()
                } catch (_: Throwable) {
                    Toast.makeText(this@CrashReportActivity, "Copy nahi ho paya", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(copyButton)

        val shareButton = Button(this).apply {
            text = "Share Report"
            setOnClickListener {
                try {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Holy Bible Verse Widgets — crash report")
                        putExtra(Intent.EXTRA_TEXT, reportText)
                    }
                    startActivity(Intent.createChooser(send, "Report bhej dein"))
                } catch (_: Throwable) {
                    Toast.makeText(this@CrashReportActivity, "Share nahi ho paya", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(shareButton)

        val closeButton = Button(this).apply {
            text = "Close"
            setOnClickListener { finish() }
        }
        root.addView(closeButton)

        val traceView = TextView(this).apply {
            text = reportText
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(0x33, 0x33, 0x33))
            setTextIsSelectable(true)
            gravity = Gravity.START
            setPadding(0, dp(16), 0, 0)
        }
        root.addView(traceView)

        val scroll = ScrollView(this).apply { addView(root) }
        setContentView(scroll)
    }
}

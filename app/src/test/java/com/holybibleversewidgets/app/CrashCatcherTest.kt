package com.holybibleversewidgets.app

import android.content.Context
import com.holybibleversewidgets.app.crash.CrashCatcher
import java.util.Date
import org.junit.Assert.assertTrue
import org.junit.Test

class CrashCatcherTest {

    @Test
    fun stackTraceTextContainsExceptionAndCause() {
        val cause = IllegalStateException("inner boom")
        val outer = RuntimeException("outer boom", cause)
        val text = CrashCatcher.stackTraceText(outer)
        assertTrue(text.contains("RuntimeException"))
        assertTrue(text.contains("outer boom"))
        assertTrue(text.contains("Caused by"))
        assertTrue(text.contains("IllegalStateException"))
        assertTrue(text.contains("inner boom"))
    }

    @Test
    fun buildReportTextContainsVersionThreadAndTrace() {
        val error = NullPointerException("null here")
        val text = CrashCatcher.buildReportText("1.0.10", "main", error)
        assertTrue(text.contains("Holy Bible Verse Widgets"))
        assertTrue(text.contains("1.0.10"))
        assertTrue(text.contains("main"))
        assertTrue(text.contains("NullPointerException"))
        assertTrue(text.contains("null here"))
    }

    @Test
    fun reportFileNameHasExpectedShape() {
        val name = CrashCatcher.reportFileName(Date(1793198400000L))
        assertTrue(name.startsWith("crash-report-"))
        assertTrue(name.endsWith(".txt"))
    }

    @Test
    fun holyBibleAppOverridesAttachBaseContext() {
        // Belt-and-braces: the crash handler must be installed in
        // attachBaseContext (runs before ANY content provider), not only in
        // onCreate / the early provider — the fixed2 build proved a provider
        // install alone can fail to catch a pre-onCreate crash.
        val m = HolyBibleApp::class.java.getDeclaredMethod(
            "attachBaseContext", Context::class.java
        )
        assertTrue(m.declaringClass == HolyBibleApp::class.java)
    }
}

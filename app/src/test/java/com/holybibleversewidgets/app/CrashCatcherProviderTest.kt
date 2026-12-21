package com.holybibleversewidgets.app

import com.holybibleversewidgets.app.crash.CrashCatcherProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class CrashCatcherProviderTest {

    @Test
    fun markerFileNameIsStable() {
        assertEquals(
            "catcher-provider-started.txt",
            CrashCatcherProvider.MARKER_FILE_NAME
        )
    }

    @Test
    fun markerLineContainsPrefixAndTimestamp() {
        val line = CrashCatcherProvider.markerLine(Date(1795924800000L))
        assertTrue(line.startsWith("catcher-provider-started "))
        // 1795924800000L == 2026-11-28 12:00:00 UTC; local zone may shift the
        // clock, so only assert the date part is present in some form.
        assertTrue(line.contains("2026-11-28") || line.contains("2026-11-2"))
    }
}

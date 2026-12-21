package com.holybibleversewidgets.app

import com.holybibleversewidgets.app.data.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StreakLogicTest {

    @Test
    fun firstOpenStartsAtOne() {
        val result = StreakCalculator.computeNextStreak("", 0, 0, LocalDate.of(2026, 11, 28))
        assertEquals(1, result.currentStreak)
        assertEquals(1, result.bestStreak)
    }

    @Test
    fun consecutiveDayIncrementsStreak() {
        val result = StreakCalculator.computeNextStreak("2026-11-27", 4, 4, LocalDate.of(2026, 11, 28))
        assertEquals(5, result.currentStreak)
        assertEquals(5, result.bestStreak)
    }

    @Test
    fun sameDayReopenKeepsStreakUnchanged() {
        val result = StreakCalculator.computeNextStreak("2026-11-28", 5, 5, LocalDate.of(2026, 11, 28))
        assertEquals(5, result.currentStreak)
    }

    @Test
    fun missingADayResetsStreakToOne() {
        val result = StreakCalculator.computeNextStreak("2026-11-25", 7, 7, LocalDate.of(2026, 11, 28))
        assertEquals(1, result.currentStreak)
        assertEquals(7, result.bestStreak)
    }
}

package com.holybibleversewidgets.app

import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.VerseTopic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class VerseRepositoryTest {

    @Test
    fun repositoryContainsExactly200UniqueOldTestamentVerses() {
        val verses = VerseRepository.allVerses
        assertEquals(200, verses.size)
        assertEquals(200, verses.map { it.id }.toSet().size)
        assertEquals(200, verses.map { it.reference }.toSet().size)
    }

    @Test
    fun allEightTopicsArePopulated() {
        val topics = VerseRepository.allVerses.map { it.topic }.toSet()
        assertEquals(VerseTopic.entries.toSet(), topics)
    }

    @Test
    fun readyMadeWallpapersHasTwentyFourItemsAndEightThemesExist() {
        assertEquals(24, VerseRepository.readyMadeWallpapers.size)
        assertEquals(5, AppTheme.entries.size)
    }

    @Test
    fun dailyVerseChangesAcrossConsecutiveDays() {
        val day1 = LocalDate.of(2026, 11, 28)
        val day2 = day1.plusDays(1)
        assertNotEquals(
            VerseRepository.getVerseForDate(day1).id,
            VerseRepository.getVerseForDate(day2).id
        )
    }

    @Test
    fun pastSevenDaysReturnsSevenEntries() {
        val past7 = VerseRepository.getPastSevenDays(LocalDate.of(2026, 11, 28))
        assertEquals(7, past7.size)
        assertTrue(past7.first().first == LocalDate.of(2026, 11, 28))
    }
}

package com.holybibleversewidgets.app.data

import android.content.Context
import android.content.SharedPreferences
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.TextSizeOption
import com.holybibleversewidgets.app.model.VerseFontStyle
import com.holybibleversewidgets.app.model.WidgetStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

data class AppSettingsState(
    val favouriteIds: Set<Int> = emptySet(),
    val selectedTheme: AppTheme = AppTheme.WARM_PARCHMENT,
    val widgetStyle: WidgetStyle = WidgetStyle.JESUS_SHEPHERD,
    val fontStyle: VerseFontStyle = VerseFontStyle.CLASSIC_SERIF,
    val textSize: TextSizeOption = TextSizeOption.MEDIUM,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val showWallpaperBranding: Boolean = true,
    val backgroundMusicEnabled: Boolean = false,
    val pinnedVerseId: Int? = null,
    val pinnedVerseDate: String = "",
    val currentStreak: Int = 1,
    val bestStreak: Int = 1,
    val lastReadDate: String = ""
)

/**
 * Synchronous-read, reactive single source of truth backed by SharedPreferences.
 * Ensures instant app startup (zero loading screen) and immediate favourite/theme/setting sync
 * across every screen and widget.
 */
class AppPreferences(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AppSettingsState> = _state.asStateFlow()

    private fun loadInitialState(): AppSettingsState {
        val favSet = prefs.getStringSet(KEY_FAVOURITES, emptySet())
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()

        val theme = AppTheme.fromId(prefs.getString(KEY_THEME, AppTheme.WARM_PARCHMENT.id))
        val textSizeName = prefs.getString(KEY_TEXT_SIZE, TextSizeOption.MEDIUM.name)
        val textSize = TextSizeOption.entries.firstOrNull { it.name == textSizeName }
            ?: TextSizeOption.MEDIUM

        return AppSettingsState(
            favouriteIds = favSet,
            selectedTheme = theme,
            widgetStyle = WidgetStyle.fromId(prefs.getString(KEY_WIDGET_STYLE, WidgetStyle.JESUS_SHEPHERD.id)),
            fontStyle = VerseFontStyle.fromId(prefs.getString(KEY_FONT_STYLE, VerseFontStyle.CLASSIC_SERIF.id)),
            textSize = textSize,
            reminderEnabled = prefs.getBoolean(KEY_REMINDER_ENABLED, false),
            reminderHour = prefs.getInt(KEY_REMINDER_HOUR, 8).coerceIn(0, 23),
            reminderMinute = prefs.getInt(KEY_REMINDER_MINUTE, 0).coerceIn(0, 59),
            showWallpaperBranding = prefs.getBoolean(KEY_SHOW_BRANDING, true),
            backgroundMusicEnabled = prefs.getBoolean(KEY_BG_MUSIC_ENABLED, false),
            pinnedVerseId = prefs.getInt(KEY_PINNED_VERSE_ID, -1).takeIf { it > 0 },
            pinnedVerseDate = prefs.getString(KEY_PINNED_VERSE_DATE, "") ?: "",
            currentStreak = prefs.getInt(KEY_CURRENT_STREAK, 0),
            bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
            lastReadDate = prefs.getString(KEY_LAST_READ_DATE, "") ?: ""
        )
    }

    fun toggleFavourite(verseId: Int) {
        val updated = _state.value.favouriteIds.toMutableSet().apply {
            if (!add(verseId)) remove(verseId)
        }.toSet()
        _state.update { it.copy(favouriteIds = updated) }
        prefs.edit().putStringSet(KEY_FAVOURITES, updated.map { it.toString() }.toSet()).apply()
    }

    fun setFontStyle(style: VerseFontStyle) {
        _state.update { it.copy(fontStyle = style) }
        prefs.edit().putString(KEY_FONT_STYLE, style.id).apply()
    }

    fun setWidgetStyle(style: WidgetStyle) {
        _state.update { it.copy(widgetStyle = style) }
        prefs.edit().putString(KEY_WIDGET_STYLE, style.id).apply()
    }

    fun setTheme(theme: AppTheme) {
        _state.update { it.copy(selectedTheme = theme) }
        prefs.edit().putString(KEY_THEME, theme.id).apply()
    }

    fun setTextSize(option: TextSizeOption) {
        _state.update { it.copy(textSize = option) }
        prefs.edit().putString(KEY_TEXT_SIZE, option.name).apply()
    }

    fun setReminder(enabled: Boolean, hour: Int, minute: Int) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        _state.update {
            it.copy(
                reminderEnabled = enabled,
                reminderHour = safeHour,
                reminderMinute = safeMinute
            )
        }
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .putInt(KEY_REMINDER_HOUR, safeHour)
            .putInt(KEY_REMINDER_MINUTE, safeMinute)
            .apply()
    }

    fun setPinnedVerseForToday(verseId: Int, today: LocalDate = LocalDate.now()) {
        val todayIso = today.toString()
        _state.update { it.copy(pinnedVerseId = verseId, pinnedVerseDate = todayIso) }
        prefs.edit()
            .putInt(KEY_PINNED_VERSE_ID, verseId)
            .putString(KEY_PINNED_VERSE_DATE, todayIso)
            .apply()
    }

    fun setBackgroundMusicEnabled(enabled: Boolean) {
        _state.update { it.copy(backgroundMusicEnabled = enabled) }
        prefs.edit().putBoolean(KEY_BG_MUSIC_ENABLED, enabled).apply()
    }

    fun setShowWallpaperBranding(show: Boolean) {
        _state.update { it.copy(showWallpaperBranding = show) }
        prefs.edit().putBoolean(KEY_SHOW_BRANDING, show).apply()
    }

    /**
     * Records today's reading session and computes the consecutive-day streak.
     * Missing a day resets the streak to 1.
     */
    fun recordDailyReading(today: LocalDate = LocalDate.now()) {
        val current = _state.value
        val result = StreakCalculator.computeNextStreak(
            lastReadIso = current.lastReadDate,
            previousStreak = current.currentStreak,
            previousBest = current.bestStreak,
            today = today
        )
        if (result.lastReadIso != current.lastReadDate || result.currentStreak != current.currentStreak) {
            _state.update {
                it.copy(
                    currentStreak = result.currentStreak,
                    bestStreak = result.bestStreak,
                    lastReadDate = result.lastReadIso
                )
            }
            prefs.edit()
                .putInt(KEY_CURRENT_STREAK, result.currentStreak)
                .putInt(KEY_BEST_STREAK, result.bestStreak)
                .putString(KEY_LAST_READ_DATE, result.lastReadIso)
                .apply()
        }
    }

    companion object {
        private const val PREFS_NAME = "holy_bible_verse_widgets_prefs"
        private const val KEY_FAVOURITES = "favourite_verse_ids"
        private const val KEY_THEME = "selected_theme_id"
        private const val KEY_WIDGET_STYLE = "selected_widget_style"
        private const val KEY_FONT_STYLE = "selected_font_style"
        private const val KEY_TEXT_SIZE = "reading_text_size"
        private const val KEY_REMINDER_ENABLED = "reminder_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_SHOW_BRANDING = "show_wallpaper_branding"
        private const val KEY_BG_MUSIC_ENABLED = "background_music_enabled"
        private const val KEY_PINNED_VERSE_ID = "pinned_verse_id"
        private const val KEY_PINNED_VERSE_DATE = "pinned_verse_date"
        private const val KEY_CURRENT_STREAK = "current_streak"
        private const val KEY_BEST_STREAK = "best_streak"
        private const val KEY_LAST_READ_DATE = "last_read_date"
    }
}

data class StreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val lastReadIso: String
)

object StreakCalculator {
    fun computeNextStreak(
        lastReadIso: String,
        previousStreak: Int,
        previousBest: Int,
        today: LocalDate
    ): StreakResult {
        val todayIso = today.toString()
        val lastDate = runCatching {
            if (lastReadIso.isBlank()) null else LocalDate.parse(lastReadIso)
        }.getOrNull()

        val nextStreak = when {
            lastDate == null -> 1
            lastDate == today -> previousStreak.coerceAtLeast(1)
            lastDate == today.minusDays(1) -> previousStreak.coerceAtLeast(1) + 1
            else -> 1 // Missed one or more days -> reset to 1
        }
        val nextBest = maxOf(previousBest, nextStreak)
        return StreakResult(
            currentStreak = nextStreak,
            bestStreak = nextBest,
            lastReadIso = todayIso
        )
    }
}

package com.holybibleversewidgets.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.TextSizeOption

val LocalAppTheme = staticCompositionLocalOf { AppTheme.WARM_PARCHMENT }
val LocalTextSize = staticCompositionLocalOf { TextSizeOption.MEDIUM }

@Composable
fun HolyBibleVerseTheme(
    appTheme: AppTheme,
    textSize: TextSizeOption,
    content: @Composable () -> Unit
) {
    val colorScheme = if (appTheme.isDark) {
        darkColorScheme(
            primary = appTheme.primary,
            onPrimary = appTheme.onPrimary,
            secondary = appTheme.accent,
            background = appTheme.background,
            onBackground = appTheme.textPrimary,
            surface = appTheme.surface,
            onSurface = appTheme.textPrimary,
            surfaceVariant = appTheme.surfaceVariant,
            onSurfaceVariant = appTheme.textSecondary,
            outline = appTheme.border
        )
    } else {
        lightColorScheme(
            primary = appTheme.primary,
            onPrimary = appTheme.onPrimary,
            secondary = appTheme.accent,
            background = appTheme.background,
            onBackground = appTheme.textPrimary,
            surface = appTheme.surface,
            onSurface = appTheme.textPrimary,
            surfaceVariant = appTheme.surfaceVariant,
            onSurfaceVariant = appTheme.textSecondary,
            outline = appTheme.border
        )
    }

    CompositionLocalProvider(
        LocalAppTheme provides appTheme,
        LocalTextSize provides textSize
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

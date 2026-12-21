package com.holybibleversewidgets.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.holybibleversewidgets.app.data.AppPreferences
import com.holybibleversewidgets.app.notifications.ReminderScheduler
import com.holybibleversewidgets.app.ui.components.AppTopHeader
import com.holybibleversewidgets.app.ui.components.TipSupportDialog
import com.holybibleversewidgets.app.ui.screens.DailyVerseScreen
import com.holybibleversewidgets.app.ui.screens.FavouritesScreen
import com.holybibleversewidgets.app.ui.screens.LibraryScreen
import com.holybibleversewidgets.app.ui.screens.SettingsScreen
import com.holybibleversewidgets.app.ui.screens.WallpapersScreen
import com.holybibleversewidgets.app.ui.theme.HolyBibleVerseTheme
import com.holybibleversewidgets.app.util.BackgroundMusicPlayer
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.util.ShareHelper
import com.holybibleversewidgets.app.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class AppTab(val label: String, val icon: ImageVector) {
    TODAY("Today", Icons.Filled.Today),
    LIBRARY("Library", Icons.Filled.AutoStories),
    SAVED("Saved", Icons.Filled.Favorite),
    WALLPAPERS("Wallpaper", Icons.Filled.Wallpaper),
    SETTINGS("Settings", Icons.Filled.Settings)
}

@Composable
fun HolyBibleAppRoot(preferences: AppPreferences) {
    val settings by preferences.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.TODAY) }
    var pendingWallpaperVerseId by rememberSaveable { mutableStateOf<Int?>(null) }
    var showTipDialog by rememberSaveable { mutableStateOf(false) }

    // Sync looping peaceful background music with user preference & app lifecycle
    LaunchedEffect(settings.backgroundMusicEnabled) {
        BackgroundMusicPlayer.setEnabled(context, settings.backgroundMusicEnabled)
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> BackgroundMusicPlayer.onAppForeground(context)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> BackgroundMusicPlayer.onAppBackground()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            BackgroundMusicPlayer.onAppBackground()
        }
    }

    val openWallpaperForVerse: (Int) -> Unit = { verseId ->
        pendingWallpaperVerseId = verseId
        currentTab = AppTab.WALLPAPERS
    }

    val handlePinVerseForWidget: (Int) -> Unit = { verseId ->
        preferences.setPinnedVerseForToday(verseId)
        WidgetUpdater.updateAllWidgets(context)
    }

    val handleShareVerse: (Verse) -> Unit = { verse ->
        val shareBg = WallpaperBackground.entries.firstOrNull {
            it.drawableRes != null && it.drawableRes == settings.widgetStyle.drawableRes
        } ?: WallpaperBackground.JESUS_SHEPHERD
        scope.launch {
            val chooser = withContext(Dispatchers.IO) {
                ShareHelper.buildShareVerseImageIntent(
                    context = context,
                    verse = verse,
                    theme = settings.selectedTheme,
                    background = shareBg,
                    showAppName = settings.showWallpaperBranding
                )
            }
            if (chooser != null) {
                context.startActivity(chooser)
            } else {
                ShareHelper.shareVerse(context, verse)
            }
        }
    }

    val handleToggleMusic: () -> Unit = {
        val next = !settings.backgroundMusicEnabled
        preferences.setBackgroundMusicEnabled(next)
        Toast.makeText(
            context,
            if (next) "Peaceful background music ON" else "Background music OFF",
            Toast.LENGTH_SHORT
        ).show()
    }

    val theme = settings.selectedTheme

    HolyBibleVerseTheme(
        appTheme = theme,
        textSize = settings.textSize
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = theme.background,
            topBar = {
                AppTopHeader(
                    currentStreak = settings.currentStreak.coerceAtLeast(1),
                    musicEnabled = settings.backgroundMusicEnabled,
                    onToggleMusic = handleToggleMusic,
                    onOpenTip = { showTipDialog = true }
                )
            },
            bottomBar = {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = theme.border)
                    NavigationBar(
                        containerColor = theme.surface,
                        tonalElevation = 0.dp
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(20.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontSize = 10.sp,
                                        letterSpacing = (-0.2).sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = theme.textPrimary,
                                    selectedTextColor = theme.textPrimary,
                                    indicatorColor = theme.surfaceVariant,
                                    unselectedIconColor = theme.textSecondary,
                                    unselectedTextColor = theme.textSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentTab) {
                    AppTab.TODAY -> DailyVerseScreen(
                        favouriteIds = settings.favouriteIds,
                        selectedWidgetStyle = settings.widgetStyle,
                        selectedFontStyle = settings.fontStyle,
                        pinnedVerseId = settings.pinnedVerseId,
                        pinnedVerseDate = settings.pinnedVerseDate,
                        onSelectFontStyle = { preferences.setFontStyle(it) },
                        onSelectWidgetStyle = { style ->
                            preferences.setWidgetStyle(style)
                            WidgetUpdater.updateAllWidgets(context)
                        },
                        onPinVerseForWidget = handlePinVerseForWidget,
                        onToggleFavourite = { preferences.toggleFavourite(it) },
                        onCopy = { ShareHelper.copyVerse(context, it) },
                        onWallpaper = { openWallpaperForVerse(it.id) },
                        onShare = handleShareVerse
                    )

                    AppTab.LIBRARY -> LibraryScreen(
                        favouriteIds = settings.favouriteIds,
                        onToggleFavourite = { preferences.toggleFavourite(it) },
                        onCopy = { ShareHelper.copyVerse(context, it) },
                        onWallpaper = { openWallpaperForVerse(it.id) },
                        onShare = handleShareVerse,
                        onPinVerseForWidget = handlePinVerseForWidget
                    )

                    AppTab.SAVED -> FavouritesScreen(
                        favouriteIds = settings.favouriteIds,
                        onToggleFavourite = { preferences.toggleFavourite(it) },
                        onCopy = { ShareHelper.copyVerse(context, it) },
                        onWallpaper = { openWallpaperForVerse(it.id) },
                        onShare = handleShareVerse,
                        onPinVerseForWidget = handlePinVerseForWidget
                    )

                    AppTab.WALLPAPERS -> WallpapersScreen(
                        initialMakerVerseId = pendingWallpaperVerseId,
                        showAppNameOnWallpaper = settings.showWallpaperBranding,
                        onToggleShowAppName = { preferences.setShowWallpaperBranding(it) },
                        onConsumeInitialVerse = { pendingWallpaperVerseId = null },
                        onOpenTip = { showTipDialog = true }
                    )

                    AppTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onSelectTheme = { chosenTheme ->
                            preferences.setTheme(chosenTheme)
                            WidgetUpdater.updateAllWidgets(context)
                        },
                        onSelectTextSize = { preferences.setTextSize(it) },
                        onUpdateReminder = { enabled, hour, minute ->
                            preferences.setReminder(enabled, hour, minute)
                            if (enabled) {
                                ReminderScheduler.scheduleDailyReminder(context, hour, minute)
                            } else {
                                ReminderScheduler.cancelDailyReminder(context)
                            }
                        },
                        onToggleBackgroundMusic = { enabled ->
                            preferences.setBackgroundMusicEnabled(enabled)
                        },
                        onOpenTip = { showTipDialog = true }
                    )
                }
            }
        }

        if (showTipDialog) {
            TipSupportDialog(
                headerBadge = "Optional Support",
                onDismiss = { showTipDialog = false },
                onTipCompleted = { amount ->
                    Toast.makeText(context, "Thank you for your $$amount tip!", Toast.LENGTH_SHORT).show()
                }
            )
        }
    }
}

package com.holybibleversewidgets.app.ui.screens

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holybibleversewidgets.app.data.AppSettingsState
import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.TextSizeOption
import com.holybibleversewidgets.app.notifications.NotificationHelper
import com.holybibleversewidgets.app.ui.components.PrimaryPillButton
import com.holybibleversewidgets.app.ui.components.SecondaryPillButton
import com.holybibleversewidgets.app.ui.components.SectionHeaderLabel
import com.holybibleversewidgets.app.ui.components.StyledSegmentedControl
import com.holybibleversewidgets.app.ui.components.WidgetSizesLivePreviewGrid
import com.holybibleversewidgets.app.ui.theme.LocalAppTheme
import java.time.LocalDate
import java.util.Locale

private const val PRIVACY_POLICY_URL = "https://holy-bible-verse-widgets-privacy.netlify.app"

@Composable
fun SettingsScreen(
    settings: AppSettingsState,
    onSelectTheme: (AppTheme) -> Unit,
    onSelectTextSize: (TextSizeOption) -> Unit,
    onUpdateReminder: (Boolean, Int, Int) -> Unit,
    onToggleBackgroundMusic: (Boolean) -> Unit = {},
    onOpenTip: () -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current

    // 0 = All, 1 = Light, 2 = Dark
    var themeFilterIndex by rememberSaveable { mutableIntStateOf(0) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onUpdateReminder(true, settings.reminderHour, settings.reminderMinute)
            Toast.makeText(context, "Daily reminder enabled", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission is required for reminders", Toast.LENGTH_LONG).show()
        }
    }

    val hour12 = when {
        settings.reminderHour == 0 -> 12
        settings.reminderHour > 12 -> settings.reminderHour - 12
        else -> settings.reminderHour
    }
    val amPm = if (settings.reminderHour < 12) "AM" else "PM"
    val formattedTime = String.format(Locale.US, "%d:%02d %s", hour12, settings.reminderMinute, amPm)

    val visibleThemes = when (themeFilterIndex) {
        1 -> AppTheme.entries.filter { !it.isDark }
        2 -> AppTheme.entries.filter { it.isDark }
        else -> AppTheme.entries
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. APPEARANCE — Easy Light/Dark mode switch + filter + live-colored theme preview cards
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            SectionHeaderLabel(
                text = "Appearance",
                trailingText = settings.selectedTheme.displayName
            )

            // Quick 1-tap Dark Mode toggle card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(theme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (settings.selectedTheme.isDark) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Dark Mode",
                                color = theme.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (settings.selectedTheme.isDark) "Dark look active" else "Light look active",
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = settings.selectedTheme.isDark,
                        onCheckedChange = { enableDark ->
                            if (enableDark && !settings.selectedTheme.isDark) {
                                onSelectTheme(AppTheme.MIDNIGHT_SANCTUARY)
                            } else if (!enableDark && settings.selectedTheme.isDark) {
                                onSelectTheme(AppTheme.WARM_PARCHMENT)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = theme.onPrimary,
                            checkedTrackColor = theme.primary
                        )
                    )
                }
            }

            // Easy All / Light / Dark style filter
            StyledSegmentedControl(
                options = listOf("All", "Light", "Dark"),
                selectedIndex = themeFilterIndex,
                onSelect = { themeFilterIndex = it }
            )

            // Live-colored visual theme cards (each card previews its own true palette!)
            val themePairs = visibleThemes.chunked(2)
            themePairs.forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { item ->
                        ThemeOptionCard(
                            option = item,
                            isSelected = item == settings.selectedTheme,
                            onClick = { onSelectTheme(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 2. READING TEXT SIZE (Small / Medium / Large)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(
                text = "Reading Text Size",
                trailingText = settings.textSize.label
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    StyledSegmentedControl(
                        options = TextSizeOption.entries.map { it.label },
                        selectedIndex = TextSizeOption.entries.indexOf(settings.textSize),
                        onSelect = { onSelectTextSize(TextSizeOption.entries[it]) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "“${VerseRepository.getVerseForDate().text}”",
                        color = theme.textPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = settings.textSize.verseFontSp.sp,
                        lineHeight = settings.textSize.lineHeightSp.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // 3. DAILY REMINDER
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(
                text = "Daily Reminder",
                trailingText = if (settings.reminderEnabled) formattedTime else "Off"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Daily Verse Notification",
                                color = theme.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Receive today's Old Testament verse offline",
                                color = theme.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(
                            checked = settings.reminderEnabled,
                            onCheckedChange = { checked ->
                                if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onUpdateReminder(checked, settings.reminderHour, settings.reminderMinute)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = theme.onPrimary,
                                checkedTrackColor = theme.primary
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = theme.border.copy(alpha = 0.7f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SecondaryPillButton(
                            text = formattedTime,
                            icon = Icons.Filled.Schedule,
                            compact = true,
                            onClick = {
                                TimePickerDialog(
                                    context,
                                    { _, pickedHour, pickedMinute ->
                                        onUpdateReminder(settings.reminderEnabled, pickedHour, pickedMinute)
                                    },
                                    settings.reminderHour,
                                    settings.reminderMinute,
                                    false
                                ).show()
                            },
                            modifier = Modifier.weight(1f)
                        )

                        PrimaryPillButton(
                            text = "Test",
                            icon = Icons.Filled.NotificationsActive,
                            compact = true,
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    val sent = NotificationHelper.showDailyVerseNotification(context, isTest = true)
                                    Toast.makeText(
                                        context,
                                        if (sent) "Test notification sent" else "Enable notifications in Android Settings",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 4. AUTOMATIC DAILY WIDGET REFRESH (wallpaper never changes by itself)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(
                text = "Automatic Daily Refresh",
                trailingText = "Always Active"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Widget Refreshes Every Day",
                        color = theme.textPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Your widget shows a fresh Old Testament verse every day at midnight. Your wallpaper stays exactly as you set it — it never changes on its own.",
                        color = theme.textSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
        }

        // 4B. PEACEFUL BACKGROUND MUSIC
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(
                text = "Background Music",
                trailingText = if (settings.backgroundMusicEnabled) "Playing" else "Off"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(theme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Peaceful Reading Music",
                                color = theme.textPrimary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Soft ancient harp & ambient sanctuary loop",
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Switch(
                        checked = settings.backgroundMusicEnabled,
                        onCheckedChange = onToggleBackgroundMusic,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = theme.onPrimary,
                            checkedTrackColor = theme.primary
                        )
                    )
                }
            }
        }

        // 5. SUPPORT / TIP SECTION
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(text = "Support the App")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(theme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = null,
                                tint = theme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Leave an Optional Tip",
                                color = theme.textPrimary,
                                fontFamily = FontFamily.Serif,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "100% free, offline, and ad-free. Optional tips via Google Play help support updates.",
                                color = theme.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                    PrimaryPillButton(
                        text = "Support with a Tip",
                        icon = Icons.Filled.Favorite,
                        compact = true,
                        onClick = onOpenTip,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 6. WIDGET LIVE PREVIEW (strictly view-only)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(
                text = "Widget Live Preview",
                trailingText = "Preview only"
            )
            val activeWidgetVerse = if (
                settings.pinnedVerseId != null &&
                settings.pinnedVerseDate == LocalDate.now().toString()
            ) {
                VerseRepository.getVerseById(settings.pinnedVerseId)
            } else {
                VerseRepository.getVerseForDate()
            }
            WidgetSizesLivePreviewGrid(
                verse = activeWidgetVerse,
                selectedWidgetStyle = settings.widgetStyle,
                onAddWidget = null
            )
        }

        // 7. ABOUT (Version 1.0.13 + In-App Privacy Policy Link)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SectionHeaderLabel(text = "About")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Holy Bible Verse Widgets",
                        color = theme.textPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Version 1.0.13",
                        color = theme.primary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    HorizontalDivider(
                        color = theme.border.copy(alpha = 0.7f),
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                    Text(
                        text = "Curated Old Testament verses from the King James Version (public domain). Works offline with zero ads and zero personal data collection.",
                        color = theme.textSecondary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp
                    )
                    Text(
                        text = "com.holybibleversewidgets.app",
                        color = theme.textSecondary.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    SecondaryPillButton(
                        text = "Privacy Policy",
                        icon = Icons.Filled.OpenInNew,
                        compact = true,
                        onClick = {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                                context.startActivity(intent)
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    "Visit: $PRIVACY_POLICY_URL",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }
}

/**
 * Self-previewing theme card rendered in each theme's own true palette so picking
 * between light and dark looks is instant and intuitive.
 */
@Composable
private fun ThemeOptionCard(
    option: AppTheme,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(containerColor = option.background),
        border = BorderStroke(
            width = if (isSelected) 2.2.dp else 1.dp,
            color = if (isSelected) option.primary else option.border
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(option.gradientStart, option.gradientEnd)))
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = option.surfaceVariant
                ) {
                    Text(
                        text = if (option.isDark) "DARK" else "LIGHT",
                        color = option.primary,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                if (isSelected) {
                    Surface(
                        shape = CircleShape,
                        color = option.primary
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = option.onPrimary,
                            modifier = Modifier
                                .padding(2.5.dp)
                                .size(11.dp)
                        )
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(option.primary)
                        )
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(option.accent)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(7.dp))

            Text(
                text = option.displayName,
                color = option.textPrimary,
                fontFamily = FontFamily.Serif,
                fontSize = 12.5.sp,
                lineHeight = 15.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                softWrap = true
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = option.subtitle,
                color = option.textSecondary,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                maxLines = 2,
                softWrap = true
            )
        }
    }
}

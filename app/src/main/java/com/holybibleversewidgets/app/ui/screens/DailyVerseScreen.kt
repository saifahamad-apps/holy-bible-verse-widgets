package com.holybibleversewidgets.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Autorenew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.VerseFontStyle
import com.holybibleversewidgets.app.model.WallpaperAspectRatio
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.model.WallpaperPattern
import com.holybibleversewidgets.app.model.WidgetStyle
import com.holybibleversewidgets.app.model.WidgetStyleCategory
import com.holybibleversewidgets.app.ui.components.PrimaryPillButton
import com.holybibleversewidgets.app.ui.components.SecondaryPillButton
import com.holybibleversewidgets.app.ui.components.SectionHeaderLabel
import com.holybibleversewidgets.app.ui.components.StyledSegmentedControl
import com.holybibleversewidgets.app.ui.components.WidgetSizesLivePreviewGrid
import com.holybibleversewidgets.app.ui.theme.LocalAppTheme
import com.holybibleversewidgets.app.ui.theme.LocalTextSize
import com.holybibleversewidgets.app.wallpaper.WallpaperHelper
import com.holybibleversewidgets.app.wallpaper.WallpaperRenderer
import com.holybibleversewidgets.app.wallpaper.WallpaperTarget
import com.holybibleversewidgets.app.widget.WidgetSize
import com.holybibleversewidgets.app.widget.WidgetUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DailyVerseScreen(
    favouriteIds: Set<Int>,
    selectedWidgetStyle: WidgetStyle,
    selectedFontStyle: VerseFontStyle,
    pinnedVerseId: Int? = null,
    pinnedVerseDate: String = "",
    onSelectFontStyle: (VerseFontStyle) -> Unit,
    onSelectWidgetStyle: (WidgetStyle) -> Unit,
    onPinVerseForWidget: (Int) -> Unit = {},
    onToggleFavourite: (Int) -> Unit,
    onCopy: (Verse) -> Unit,
    @Suppress("UNUSED_PARAMETER") onWallpaper: (Verse) -> Unit = {},
    onShare: (Verse) -> Unit
) {
    val theme = LocalAppTheme.current
    val textSize = LocalTextSize.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedSegment by rememberSaveable { mutableIntStateOf(0) } // 0=Daily, 1=Widgets, 2=7 Days
    var dayOffset by rememberSaveable { mutableIntStateOf(0) }
    var styleCategoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var showManualWidgetHelp by remember { mutableStateOf(false) }
    var isSettingWallpaper by remember { mutableStateOf(false) }

    val categories = WidgetStyleCategory.entries
    val activeCategory = categories[styleCategoryIndex.coerceIn(0, categories.lastIndex)]
    val filteredStyles = remember(activeCategory) {
        if (activeCategory == WidgetStyleCategory.ALL) {
            WidgetStyle.entries
        } else {
            WidgetStyle.entries.filter { it.category == activeCategory }
        }
    }

    val today = remember { LocalDate.now() }
    val activeDate = today.plusDays(dayOffset.toLong())
    val activeVerse = VerseRepository.getVerseForDate(activeDate)
    val isFavourite = activeVerse.id in favouriteIds
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy") }

    val dayTag = when (dayOffset) {
        0 -> "Today"
        -1 -> "Yesterday"
        1 -> "Tomorrow"
        else -> if (dayOffset < 0) "${-dayOffset} days ago" else "In $dayOffset days"
    }

    val heroPhotoRes = selectedWidgetStyle.drawableRes
    val isAncientPhoto = heroPhotoRes != null && selectedWidgetStyle.category == WidgetStyleCategory.ANCIENT
    val isDarkHero = heroPhotoRes != null ||
        selectedWidgetStyle == WidgetStyle.SACRED_NIGHT_GOLD ||
        (selectedWidgetStyle == WidgetStyle.CLASSIC_THEME && theme.isDark)

    val heroTextColor = if (isDarkHero) Color.White else theme.textPrimary
    val heroAccentColor = if (isDarkHero) Color(0xFFF5D793) else theme.accent
    val heroSubColor = if (isDarkHero) Color(0xCCFFFFFF) else theme.textSecondary

    val heroFontFamily = when (selectedFontStyle) {
        VerseFontStyle.MODERN_SANS -> FontFamily.SansSerif
        else -> FontFamily.Serif
    }
    val heroFontStyle = if (selectedFontStyle == VerseFontStyle.POETIC_ITALIC) {
        FontStyle.Italic
    } else {
        FontStyle.Normal
    }
    val heroFontWeight = if (selectedFontStyle == VerseFontStyle.EDITORIAL_BOLD) {
        FontWeight.Bold
    } else {
        FontWeight.Normal
    }

    val heroBgBrush = when (selectedWidgetStyle) {
        WidgetStyle.ROYAL_PARCHMENT -> Brush.linearGradient(
            listOf(Color(0xFFFDF8EC), Color(0xFFECE0C8))
        )
        WidgetStyle.GLASS_SANCTUARY -> Brush.linearGradient(
            listOf(theme.surface, theme.surfaceVariant)
        )
        WidgetStyle.MINIMAL_EDITORIAL -> Brush.linearGradient(
            listOf(theme.surface, theme.background)
        )
        WidgetStyle.SACRED_NIGHT_GOLD -> Brush.linearGradient(
            listOf(Color(0xFF101828), Color(0xFF1F2F49))
        )
        else -> Brush.linearGradient(
            listOf(theme.gradientStart, theme.gradientEnd)
        )
    }

    fun selectNextStyle() {
        val pool = if (filteredStyles.isNotEmpty()) filteredStyles else WidgetStyle.entries
        val currentIdx = pool.indexOf(selectedWidgetStyle)
        val next = pool[(currentIdx + 1) % pool.size]
        onSelectWidgetStyle(next)
        Toast.makeText(context, "Style changed: ${next.label}", Toast.LENGTH_SHORT).show()
    }

    fun requestAddWidget(size: WidgetSize) {
        onPinVerseForWidget(activeVerse.id)
        val pinned = WidgetUpdater.requestPinWidget(context, size)
        if (pinned) {
            Toast.makeText(
                context,
                "Confirm on the pop-up to place your widget on the Home Screen",
                Toast.LENGTH_LONG
            ).show()
        } else {
            showManualWidgetHelp = true
        }
    }

    fun setCurrentVerseAsWallpaper() {
        if (isSettingWallpaper) return
        isSettingWallpaper = true
        Toast.makeText(context, "Setting wallpaper…", Toast.LENGTH_SHORT).show()
        val matchingBg = WallpaperBackground.entries.firstOrNull {
            it.drawableRes != null && it.drawableRes == selectedWidgetStyle.drawableRes
        } ?: WallpaperBackground.THEME_GRADIENT

        scope.launch {
            val result = withContext(Dispatchers.Default) {
                val bmp = WallpaperRenderer.renderWallpaper(
                    context = context,
                    verse = activeVerse,
                    theme = theme,
                    aspectRatio = WallpaperAspectRatio.PHONE_9_16,
                    background = matchingBg,
                    pattern = WallpaperPattern.DOUBLE_FRAME,
                    showAppName = true,
                    scaleFactor = 1.0f
                )
                try {
                    WallpaperHelper.applyWallpaper(context, bmp, WallpaperTarget.BOTH)
                } finally {
                    bmp.recycle()
                }
            }
            isSettingWallpaper = false
            result.onSuccess {
                Toast.makeText(context, "Wallpaper set on Home & Lock Screen", Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, "Could not set wallpaper: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
    ) {
        val isNarrow = maxWidth < 360.dp
        val horizontalPad = if (isNarrow) 12.dp else 16.dp
        val heroInnerPad = if (isNarrow) 15.dp else 20.dp
        val effectiveVerseSp = if (isNarrow) (textSize.verseFontSp - 1.5f).coerceAtLeast(15f) else textSize.verseFontSp
        val effectiveLineSp = if (isNarrow) (textSize.lineHeightSp - 2f).coerceAtLeast(22f) else textSize.lineHeightSp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPad, vertical = 4.dp)
        ) {
            StyledSegmentedControl(
                options = listOf("Daily", "Widgets", "7 Days"),
                selectedIndex = selectedSegment,
                onSelect = { selectedSegment = it }
            )

            Spacer(modifier = Modifier.height(8.dp))

            when (selectedSegment) {
                0 -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = dayTag,
                                color = theme.primary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = activeDate.format(dateFormatter),
                                color = theme.textSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (dayOffset != 0) {
                            Spacer(modifier = Modifier.width(8.dp))
                            SecondaryPillButton(
                                text = "Today",
                                onClick = { dayOffset = 0 },
                                compact = true
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Hero Daily Verse Card (tapping top-right "Next Look" switches background in 1 tap)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { dayOffset += 1 },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, theme.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(heroBgBrush)
                        ) {
                            if (heroPhotoRes != null) {
                                Image(
                                    painter = painterResource(id = heroPhotoRes),
                                    contentDescription = selectedWidgetStyle.label,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(
                                            Brush.verticalGradient(
                                                if (isAncientPhoto) {
                                                    listOf(
                                                        Color(0x9C1C120A),
                                                        Color(0x8A1C120A),
                                                        Color(0xCE160E08)
                                                    )
                                                } else {
                                                    listOf(
                                                        Color(0x990B101A),
                                                        Color(0x880B101A),
                                                        Color(0xC80B101A)
                                                    )
                                                }
                                            )
                                        )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .padding(7.dp)
                                    .border(
                                        width = 1.dp,
                                        color = if (isDarkHero) {
                                            Color(0x52F5D793)
                                        } else {
                                            theme.accent.copy(alpha = 0.28f)
                                        },
                                        shape = RoundedCornerShape(14.dp)
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = heroInnerPad, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top bar inside hero: Topic pill + 1-tap "Next Look" pill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isDarkHero) Color(0x55000000) else theme.surfaceVariant,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDarkHero) Color(0x5CF5D793) else theme.border
                                        )
                                    ) {
                                        Text(
                                            text = activeVerse.topic.displayName.uppercase(),
                                            color = if (isDarkHero) Color(0xFFF5D793) else theme.primary,
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.1.sp,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        onClick = { selectNextStyle() },
                                        shape = RoundedCornerShape(50),
                                        color = if (isDarkHero) Color(0x70000000) else theme.surface.copy(alpha = 0.92f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDarkHero) Color(0x7AF5D793) else theme.border
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = "Change look",
                                                tint = if (isDarkHero) Color(0xFFF5D793) else theme.primary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Change Look",
                                                color = if (isDarkHero) Color.White else theme.textPrimary,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = "“${activeVerse.text}”",
                                    color = heroTextColor,
                                    fontFamily = heroFontFamily,
                                    fontStyle = heroFontStyle,
                                    fontWeight = heroFontWeight,
                                    fontSize = effectiveVerseSp.sp,
                                    lineHeight = effectiveLineSp.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = activeVerse.reference,
                                    color = heroAccentColor,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "KING JAMES VERSION • TAP CARD FOR NEXT VERSE",
                                    color = heroSubColor,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Clean reading actions inside hero: Save, Copy, Share
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isDarkHero) {
                                        Color(0x5A000000)
                                    } else {
                                        theme.surface.copy(alpha = 0.90f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isDarkHero) Color(0x40FFFFFF) else theme.border
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        HeroActionItem(
                                            icon = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            label = if (isFavourite) "Saved" else "Save",
                                            tint = if (isFavourite) heroAccentColor else heroTextColor,
                                            onClick = { onToggleFavourite(activeVerse.id) }
                                        )
                                        HeroActionItem(
                                            icon = Icons.Filled.ContentCopy,
                                            label = "Copy",
                                            tint = heroTextColor,
                                            onClick = { onCopy(activeVerse) }
                                        )
                                        HeroActionItem(
                                            icon = Icons.Filled.Share,
                                            label = "Share",
                                            tint = heroTextColor,
                                            onClick = { onShare(activeVerse) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // One-tap Apply Actions: responsive row (or stacked on ultra-narrow screens)
                    if (isNarrow) {
                        PrimaryPillButton(
                            text = "Add to Widget",
                            icon = Icons.Filled.Widgets,
                            onClick = { requestAddWidget(WidgetSize.MEDIUM) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        SecondaryPillButton(
                            text = if (isSettingWallpaper) "Setting Wallpaper…" else "Set as Wallpaper",
                            icon = Icons.Filled.Wallpaper,
                            enabled = !isSettingWallpaper,
                            onClick = { setCurrentVerseAsWallpaper() },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PrimaryPillButton(
                                text = "Add Widget",
                                icon = Icons.Filled.Widgets,
                                onClick = { requestAddWidget(WidgetSize.MEDIUM) },
                                modifier = Modifier.weight(1f)
                            )
                            SecondaryPillButton(
                                text = if (isSettingWallpaper) "Setting…" else "Set Wallpaper",
                                icon = Icons.Filled.Wallpaper,
                                enabled = !isSettingWallpaper,
                                onClick = { setCurrentVerseAsWallpaper() },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Easy 1-Tap Visual Background Picker (with Ancient Times, Scenic & Classic tabs)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = theme.surface),
                        border = BorderStroke(1.dp, theme.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SectionHeaderLabel(
                                text = "Background & Widget Style",
                                trailingText = selectedWidgetStyle.label
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.forEachIndexed { idx, category ->
                                    CompactChoiceChip(
                                        label = category.label,
                                        selected = idx == styleCategoryIndex,
                                        onClick = { styleCategoryIndex = idx }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredStyles.forEach { style ->
                                    VisualStyleThumbChip(
                                        style = style,
                                        selected = style == selectedWidgetStyle,
                                        onClick = { onSelectWidgetStyle(style) }
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            SectionHeaderLabel(
                                text = "Text Style",
                                trailingText = selectedFontStyle.label
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VerseFontStyle.entries.forEach { font ->
                                    CompactChoiceChip(
                                        label = "Aa • ${font.label}",
                                        selected = font == selectedFontStyle,
                                        onClick = { onSelectFontStyle(font) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SecondaryPillButton(
                            text = "Previous",
                            icon = Icons.Filled.ArrowBack,
                            onClick = { dayOffset -= 1 },
                            modifier = Modifier.weight(1f)
                        )
                        PrimaryPillButton(
                            text = "Next",
                            icon = Icons.Filled.ArrowForward,
                            onClick = { dayOffset += 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                1 -> {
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
                                text = "Add a Verse Widget to Your Home Screen",
                                color = theme.textPrimary,
                                fontFamily = FontFamily.Serif,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Tap any Ancient Times, Scenic, or Classic background below, then tap Add on any size.",
                                color = theme.textSecondary,
                                fontSize = 11.5.sp,
                                lineHeight = 16.sp
                            )
                            PrimaryPillButton(
                                text = "Add Widget to Home Screen",
                                icon = Icons.Filled.Add,
                                compact = true,
                                onClick = { requestAddWidget(WidgetSize.MEDIUM) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = theme.surface),
                        border = BorderStroke(1.dp, theme.border),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SectionHeaderLabel(
                                text = "Widget Background",
                                trailingText = selectedWidgetStyle.label
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.forEachIndexed { idx, category ->
                                    CompactChoiceChip(
                                        label = category.label,
                                        selected = idx == styleCategoryIndex,
                                        onClick = { styleCategoryIndex = idx }
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredStyles.forEach { style ->
                                    VisualStyleThumbChip(
                                        style = style,
                                        selected = style == selectedWidgetStyle,
                                        onClick = { onSelectWidgetStyle(style) }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SectionHeaderLabel(
                        text = "Choose a Size to Add",
                        trailingText = "Auto-fits full verse"
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val widgetPreviewVerse = remember(pinnedVerseId, pinnedVerseDate, activeVerse.id, dayOffset) {
                        val todayStr = LocalDate.now().toString()
                        when {
                            dayOffset != 0 -> activeVerse
                            pinnedVerseId != null && pinnedVerseDate == todayStr ->
                                VerseRepository.getVerseById(pinnedVerseId)
                            else -> activeVerse
                        }
                    }
                    WidgetSizesLivePreviewGrid(
                        verse = widgetPreviewVerse,
                        selectedWidgetStyle = selectedWidgetStyle,
                        onAddWidget = { size -> requestAddWidget(size) }
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                else -> {
                    PastSevenDaysContent(
                        favouriteIds = favouriteIds,
                        onToggleFavourite = onToggleFavourite,
                        onCopy = onCopy,
                        onWallpaper = onWallpaper,
                        onShare = onShare,
                        onPinVerseForWidget = onPinVerseForWidget
                    )
                }
            }
        }
    }

    if (showManualWidgetHelp) {
        AlertDialog(
            onDismissRequest = { showManualWidgetHelp = false },
            containerColor = theme.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "How to Add Your Widget",
                    color = theme.textPrimary,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Your phone's launcher requires adding widgets manually:\n\n" +
                        "1. Go to your Home Screen and press & hold an empty space.\n" +
                        "2. Tap Widgets.\n" +
                        "3. Find Holy Bible Verse Widgets and drag your chosen size onto your screen.",
                    color = theme.textSecondary,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showManualWidgetHelp = false }) {
                    Text("Got It", color = theme.primary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun VisualStyleThumbChip(
    style: WidgetStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    val thumbBg = when (style) {
        WidgetStyle.ROYAL_PARCHMENT -> Brush.linearGradient(listOf(Color(0xFFFDF8EC), Color(0xFFE6D5B8)))
        WidgetStyle.SACRED_NIGHT_GOLD -> Brush.linearGradient(listOf(Color(0xFF101828), Color(0xFF233554)))
        WidgetStyle.GLASS_SANCTUARY -> Brush.linearGradient(listOf(theme.surface, theme.surfaceVariant))
        else -> Brush.linearGradient(listOf(theme.gradientStart, theme.gradientEnd))
    }

    Column(
        modifier = Modifier
            .width(74.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 74.dp, height = 52.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(thumbBg)
                .border(
                    width = if (selected) 2.2.dp else 1.dp,
                    color = if (selected) theme.primary else theme.border,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            val resId = style.drawableRes
            if (resId != null) {
                Image(
                    painter = painterResource(id = resId),
                    contentDescription = style.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x38000000))
                )
            } else {
                Text(
                    text = "Aa",
                    color = if (style == WidgetStyle.SACRED_NIGHT_GOLD) Color(0xFFF5D793) else theme.textPrimary,
                    fontFamily = FontFamily.Serif,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (selected) {
                Surface(
                    shape = CircleShape,
                    color = theme.primary,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "Selected",
                        tint = theme.onPrimary,
                        modifier = Modifier
                            .padding(2.dp)
                            .size(10.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = style.label,
            color = if (selected) theme.primary else theme.textSecondary,
            fontSize = 10.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HeroActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun CompactChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val theme = LocalAppTheme.current
    val activeBg = if (theme.isDark) theme.primary else theme.textPrimary
    val activeFg = if (theme.isDark) theme.onPrimary else Color.White

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) activeBg else theme.surfaceVariant,
        border = BorderStroke(1.dp, if (selected) activeBg else theme.border)
    ) {
        Text(
            text = label,
            color = if (selected) activeFg else theme.textPrimary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

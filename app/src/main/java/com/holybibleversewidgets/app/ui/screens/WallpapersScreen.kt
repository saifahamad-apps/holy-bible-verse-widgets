package com.holybibleversewidgets.app.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.ReadyMadeWallpaper
import com.holybibleversewidgets.app.model.WallpaperAspectRatio
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.model.WallpaperPattern
import com.holybibleversewidgets.app.ui.components.PrimaryPillButton
import com.holybibleversewidgets.app.ui.components.SecondaryPillButton
import com.holybibleversewidgets.app.ui.components.SectionHeaderLabel
import com.holybibleversewidgets.app.ui.components.StyledSegmentedControl
import com.holybibleversewidgets.app.ui.theme.LocalAppTheme
import com.holybibleversewidgets.app.wallpaper.WallpaperHelper
import com.holybibleversewidgets.app.wallpaper.WallpaperRenderer
import com.holybibleversewidgets.app.wallpaper.WallpaperTarget
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WallpapersScreen(
    initialMakerVerseId: Int?,
    showAppNameOnWallpaper: Boolean,
    onToggleShowAppName: (Boolean) -> Unit,
    onConsumeInitialVerse: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onOpenTip: () -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0=Ready-Made, 1=Maker
    var selectedVerseId by rememberSaveable { mutableIntStateOf(VerseRepository.getVerseForDate().id) }
    var selectedAspect by rememberSaveable { mutableStateOf(WallpaperAspectRatio.PHONE_9_16) }
    var selectedBackground by rememberSaveable { mutableStateOf(WallpaperBackground.JESUS_SHEPHERD) }
    var verseDropdownExpanded by remember { mutableStateOf(false) }
    var activeReadyModal by remember { mutableStateOf<ReadyMadeWallpaper?>(null) }
    var isWorking by remember { mutableStateOf(false) }

    LaunchedEffect(initialMakerVerseId) {
        if (initialMakerVerseId != null) {
            selectedVerseId = initialMakerVerseId
            selectedTab = 1
            onConsumeInitialVerse()
        }
    }

    val activeVerse = remember(selectedVerseId) { VerseRepository.getVerseById(selectedVerseId) }
    val readyMadeList = remember { VerseRepository.readyMadeWallpapers }

    fun applyOrSave(
        verseId: Int,
        aspect: WallpaperAspectRatio,
        background: WallpaperBackground,
        pattern: WallpaperPattern,
        target: WallpaperTarget?
    ) {
        if (isWorking) return
        isWorking = true
        Toast.makeText(
            context,
            if (target != null) "Setting wallpaper…" else "Saving HD PNG to Gallery…",
            Toast.LENGTH_SHORT
        ).show()
        scope.launch {
            val verse = VerseRepository.getVerseById(verseId)
            val result = withContext(Dispatchers.Default) {
                val bmp = WallpaperRenderer.renderWallpaper(
                    context = context,
                    verse = verse,
                    theme = theme,
                    aspectRatio = aspect,
                    background = background,
                    pattern = pattern,
                    showAppName = showAppNameOnWallpaper,
                    scaleFactor = 1.0f
                )
                try {
                    if (target != null) {
                        WallpaperHelper.applyWallpaper(context, bmp, target).map {
                            "Wallpaper set on ${target.label}"
                        }
                    } else {
                        WallpaperHelper.saveToGallery(context, bmp, verse.reference).map {
                            "Saved to Phone Gallery"
                        }
                    }
                } finally {
                    bmp.recycle()
                }
            }
            isWorking = false
            result.onSuccess { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            }.onFailure { err ->
                Toast.makeText(context, "Could not complete: ${err.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    fun downloadAllWallpapers() {
        if (isWorking) return
        isWorking = true
        Toast.makeText(context, "Saving HD wallpapers to Gallery…", Toast.LENGTH_SHORT).show()
        scope.launch {
            var anySaved = false
            withContext(Dispatchers.Default) {
                readyMadeList.forEach { item ->
                    val verse = VerseRepository.getVerseById(item.verseId)
                    val bmp = WallpaperRenderer.renderWallpaper(
                        context = context,
                        verse = verse,
                        theme = theme,
                        aspectRatio = WallpaperAspectRatio.PHONE_9_16,
                        background = item.background,
                        pattern = item.pattern,
                        showAppName = showAppNameOnWallpaper,
                        scaleFactor = 1.0f
                    )
                    try {
                        if (WallpaperHelper.saveToGallery(context, bmp, "HBVW_${item.id}_${verse.reference}").isSuccess) {
                            anySaved = true
                        }
                    } finally {
                        bmp.recycle()
                    }
                }
            }
            isWorking = false
            Toast.makeText(
                context,
                if (anySaved) "HD wallpapers saved to Gallery" else "Could not save wallpapers",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        StyledSegmentedControl(
            options = listOf("Ready-Made", "Maker"),
            selectedIndex = selectedTab,
            onSelect = { selectedTab = it }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (selectedTab == 0) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = theme.surface),
                border = BorderStroke(1.dp, theme.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "Tap \"Set as Wallpaper\" on any card to apply it in one tap, or tap the picture for Home / Lock options.",
                        color = theme.textSecondary,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                    SecondaryPillButton(
                        text = if (isWorking) "Saving to Gallery…" else "Download All to Gallery",
                        icon = Icons.Filled.Download,
                        enabled = !isWorking,
                        compact = true,
                        onClick = { downloadAllWallpapers() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val rows = readyMadeList.chunked(2)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { item ->
                            ReadyWallpaperTile(
                                item = item,
                                isBusy = isWorking,
                                onOpenModal = { activeReadyModal = item },
                                onSetNow = {
                                    applyOrSave(
                                        verseId = item.verseId,
                                        aspect = WallpaperAspectRatio.PHONE_9_16,
                                        background = item.background,
                                        pattern = item.pattern,
                                        target = WallpaperTarget.BOTH
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        } else {
            val previewRatio = when (selectedAspect) {
                WallpaperAspectRatio.PHONE_9_16 -> 9f / 16f
                WallpaperAspectRatio.SQUARE_1_1 -> 1f
                WallpaperAspectRatio.TABLET_16_10 -> 16f / 10f
                WallpaperAspectRatio.PC_16_9 -> 16f / 9f
            }

            val previewBitmap by produceState<Bitmap?>(
                initialValue = null,
                key1 = activeVerse.id,
                key2 = theme.id,
                key3 = "${selectedAspect.name}_${selectedBackground.name}_$showAppNameOnWallpaper"
            ) {
                value = withContext(Dispatchers.Default) {
                    WallpaperRenderer.renderWallpaper(
                        context = context,
                        verse = activeVerse,
                        theme = theme,
                        aspectRatio = selectedAspect,
                        background = selectedBackground,
                        pattern = WallpaperPattern.DOUBLE_FRAME,
                        showAppName = showAppNameOnWallpaper,
                        scaleFactor = 0.42f
                    )
                }
            }

            // Clean, frameless live preview (zero borders or lines)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val widthFraction = when (selectedAspect) {
                    WallpaperAspectRatio.PHONE_9_16 -> 0.50f
                    WallpaperAspectRatio.SQUARE_1_1 -> 0.72f
                    WallpaperAspectRatio.TABLET_16_10 -> 0.94f
                    WallpaperAspectRatio.PC_16_9 -> 1f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(widthFraction)
                        .aspectRatio(previewRatio)
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.surfaceVariant)
                        .clickable {
                            val list = VerseRepository.allVerses
                            val idx = list.indexOfFirst { it.id == selectedVerseId }.coerceAtLeast(0)
                            selectedVerseId = list[(idx + 1) % list.size].id
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = previewBitmap
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Wallpaper preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text("Rendering preview…", color = theme.textSecondary, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                    SectionHeaderLabel(text = "Verse", trailingText = activeVerse.reference)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            onClick = { verseDropdownExpanded = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = theme.surfaceVariant,
                            border = BorderStroke(1.dp, theme.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${activeVerse.reference} — ${activeVerse.text}",
                                    color = theme.textPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Select verse",
                                    tint = theme.textSecondary
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = verseDropdownExpanded,
                            onDismissRequest = { verseDropdownExpanded = false }
                        ) {
                            VerseRepository.allVerses.forEach { verse ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "${verse.reference} — ${verse.text.take(42)}…",
                                            fontSize = 13.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    onClick = {
                                        selectedVerseId = verse.id
                                        verseDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    SectionHeaderLabel(text = "Screen Size")
                    StyledSegmentedControl(
                        options = WallpaperAspectRatio.entries.map { it.label },
                        selectedIndex = WallpaperAspectRatio.entries.indexOf(selectedAspect),
                        onSelect = { selectedAspect = WallpaperAspectRatio.entries[it] }
                    )

                    SectionHeaderLabel(
                        text = "Background Style",
                        trailingText = selectedBackground.label
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WallpaperBackground.entries.forEach { bg ->
                            CompactMakerChip(
                                label = bg.label,
                                selected = selectedBackground == bg,
                                onClick = { selectedBackground = bg }
                            )
                        }
                    }

                    HorizontalDivider(color = theme.border.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Show app name on wallpaper",
                                color = theme.textPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "“Holy Bible Verse Widgets” footer",
                                color = theme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = showAppNameOnWallpaper,
                            onCheckedChange = onToggleShowAppName,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = theme.onPrimary,
                                checkedTrackColor = theme.primary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            PrimaryPillButton(
                text = if (isWorking) "Applying Wallpaper…" else "Set as Wallpaper (Home & Lock)",
                icon = Icons.Filled.Wallpaper,
                enabled = !isWorking,
                onClick = {
                    applyOrSave(
                        activeVerse.id,
                        selectedAspect,
                        selectedBackground,
                        WallpaperPattern.DOUBLE_FRAME,
                        WallpaperTarget.BOTH
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(7.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryPillButton(
                    text = "Home Screen",
                    compact = true,
                    enabled = !isWorking,
                    onClick = {
                        applyOrSave(
                            activeVerse.id,
                            selectedAspect,
                            selectedBackground,
                            WallpaperPattern.DOUBLE_FRAME,
                            WallpaperTarget.HOME_SCREEN
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
                SecondaryPillButton(
                    text = "Lock Screen",
                    compact = true,
                    enabled = !isWorking,
                    onClick = {
                        applyOrSave(
                            activeVerse.id,
                            selectedAspect,
                            selectedBackground,
                            WallpaperPattern.DOUBLE_FRAME,
                            WallpaperTarget.LOCK_SCREEN
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(7.dp))
            SecondaryPillButton(
                text = "Save to Phone Gallery",
                icon = Icons.Filled.Download,
                compact = true,
                enabled = !isWorking,
                onClick = {
                    applyOrSave(
                        activeVerse.id,
                        selectedAspect,
                        selectedBackground,
                        WallpaperPattern.DOUBLE_FRAME,
                        null
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    activeReadyModal?.let { item ->
        val verse = remember(item.verseId) { VerseRepository.getVerseById(item.verseId) }
        AlertDialog(
            onDismissRequest = { activeReadyModal = null },
            containerColor = theme.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = item.title,
                    color = theme.textPrimary,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "“${verse.text}”",
                        color = theme.textPrimary,
                        fontFamily = FontFamily.Serif,
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    Text(
                        text = "${verse.reference} • KJV",
                        color = theme.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    PrimaryPillButton(
                        text = "Set as Wallpaper (Home & Lock)",
                        icon = Icons.Filled.Wallpaper,
                        enabled = !isWorking,
                        onClick = {
                            activeReadyModal = null
                            applyOrSave(
                                item.verseId,
                                WallpaperAspectRatio.PHONE_9_16,
                                item.background,
                                item.pattern,
                                WallpaperTarget.BOTH
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryPillButton(
                            text = "Home Only",
                            compact = true,
                            enabled = !isWorking,
                            onClick = {
                                activeReadyModal = null
                                applyOrSave(
                                    item.verseId,
                                    WallpaperAspectRatio.PHONE_9_16,
                                    item.background,
                                    item.pattern,
                                    WallpaperTarget.HOME_SCREEN
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryPillButton(
                            text = "Lock Only",
                            compact = true,
                            enabled = !isWorking,
                            onClick = {
                                activeReadyModal = null
                                applyOrSave(
                                    item.verseId,
                                    WallpaperAspectRatio.PHONE_9_16,
                                    item.background,
                                    item.pattern,
                                    WallpaperTarget.LOCK_SCREEN
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    SecondaryPillButton(
                        text = "Save to Phone Gallery",
                        icon = Icons.Filled.Download,
                        compact = true,
                        enabled = !isWorking,
                        onClick = {
                            activeReadyModal = null
                            applyOrSave(
                                item.verseId,
                                WallpaperAspectRatio.PHONE_9_16,
                                item.background,
                                item.pattern,
                                null
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { activeReadyModal = null }) {
                    Text("Close", color = theme.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun ReadyWallpaperTile(
    item: ReadyMadeWallpaper,
    isBusy: Boolean,
    onOpenModal: () -> Unit,
    onSetNow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val verse = remember(item.verseId) { VerseRepository.getVerseById(item.verseId) }
    val photoRes = item.background.drawableRes
    val isDarkTile = photoRes != null || theme.isDark

    Column(modifier = modifier) {
        // Clean, frameless, Play Store-photogenic wallpaper tile — zero borders or hairlines
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clickable(onClick = onOpenModal),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = theme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(listOf(theme.gradientStart, theme.gradientEnd))
                    )
            ) {
                if (photoRes != null) {
                    Image(
                        painter = painterResource(id = photoRes),
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color(0x800B101A),
                                        Color(0xA60B101A),
                                        Color(0xCC0B101A)
                                    )
                                )
                            )
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = item.title.uppercase(),
                        color = if (isDarkTile) Color(0xFFF5D793) else theme.primary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "“${verse.text}”",
                            color = if (isDarkTile) Color.White else theme.textPrimary,
                            fontFamily = FontFamily.Serif,
                            fontSize = 11.sp,
                            lineHeight = 15.5.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = verse.reference,
                            color = if (isDarkTile) Color(0xFFF5D793) else theme.accent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = "Tap for options",
                        color = if (isDarkTile) Color(0xB3FFFFFF) else theme.textSecondary,
                        fontSize = 9.sp,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        PrimaryPillButton(
            text = "Set as Wallpaper",
            icon = Icons.Filled.Wallpaper,
            compact = true,
            enabled = !isBusy,
            onClick = onSetNow,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CompactMakerChip(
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
            fontSize = 11.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

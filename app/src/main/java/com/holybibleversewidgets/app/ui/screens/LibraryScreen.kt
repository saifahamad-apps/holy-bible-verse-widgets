package com.holybibleversewidgets.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.VerseTopic
import com.holybibleversewidgets.app.model.WallpaperAspectRatio
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.model.WallpaperPattern
import com.holybibleversewidgets.app.ui.components.SectionHeaderLabel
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

@Composable
fun LibraryScreen(
    favouriteIds: Set<Int>,
    onToggleFavourite: (Int) -> Unit,
    onCopy: (Verse) -> Unit,
    @Suppress("UNUSED_PARAMETER") onWallpaper: (Verse) -> Unit = {},
    onShare: (Verse) -> Unit,
    onPinVerseForWidget: (Int) -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var query by rememberSaveable { mutableStateOf("") }
    var selectedTopic by rememberSaveable { mutableStateOf<VerseTopic?>(null) }
    var showManualWidgetHelp by remember { mutableStateOf(false) }
    var busyVerseId by remember { mutableStateOf<Int?>(null) }

    val filtered = remember(query, selectedTopic) {
        VerseRepository.searchAndFilter(query, selectedTopic)
    }

    // All photo backgrounds (including Ancient Times, Scenic, and Art landscapes)
    val photoBackgrounds = remember {
        WallpaperBackground.entries.filter { it.drawableRes != null }
    }

    fun requestAddWidget(verseId: Int) {
        onPinVerseForWidget(verseId)
        val pinned = WidgetUpdater.requestPinWidget(context, WidgetSize.MEDIUM)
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

    fun setVerseAsWallpaper(verse: Verse, background: WallpaperBackground) {
        if (busyVerseId != null) return
        busyVerseId = verse.id
        Toast.makeText(context, "Setting wallpaper…", Toast.LENGTH_SHORT).show()
        scope.launch {
            val result = withContext(Dispatchers.Default) {
                val bmp = WallpaperRenderer.renderWallpaper(
                    context = context,
                    verse = verse,
                    theme = theme,
                    aspectRatio = WallpaperAspectRatio.PHONE_9_16,
                    background = background,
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
            busyVerseId = null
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

        // Whole Library (search + topic filter pills + photo verse cards) scrolls together as one page
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = horizontalPad,
                end = horizontalPad,
                top = 4.dp,
                bottom = 18.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "library_search_and_filters") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search verses",
                                tint = theme.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Clear search",
                                        tint = theme.textSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        placeholder = {
                            Text(
                                text = "Search word or reference (e.g. Psalm 23)",
                                color = theme.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = theme.surface,
                            unfocusedContainerColor = theme.surface,
                            focusedBorderColor = theme.primary,
                            unfocusedBorderColor = theme.border,
                            focusedTextColor = theme.textPrimary,
                            unfocusedTextColor = theme.textPrimary,
                            cursorColor = theme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SectionHeaderLabel(
                        text = "Browse Verses",
                        trailingText = selectedTopic?.displayName ?: "All Topics"
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TopicFilterPill(
                            label = "All",
                            selected = selectedTopic == null,
                            onClick = { selectedTopic = null }
                        )
                        VerseTopic.entries.forEach { topic ->
                            TopicFilterPill(
                                label = topic.displayName,
                                selected = selectedTopic == topic,
                                onClick = {
                                    selectedTopic = if (selectedTopic == topic) null else topic
                                }
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                }
            }

            if (filtered.isEmpty()) {
                item(key = "library_empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = theme.surface),
                        border = BorderStroke(1.dp, theme.border)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "No matching verses",
                                color = theme.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try a different keyword or select All to browse Old Testament verses.",
                                color = theme.textSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id }) { verse ->
                    val cardBackground = photoBackgrounds[Math.floorMod(verse.id - 1, photoBackgrounds.size)]
                    LibraryPhotoVerseCard(
                        verse = verse,
                        background = cardBackground,
                        isNarrow = isNarrow,
                        isFavourite = verse.id in favouriteIds,
                        isSettingWallpaper = busyVerseId == verse.id,
                        onToggleFavourite = { onToggleFavourite(verse.id) },
                        onCopy = { onCopy(verse) },
                        onShare = { onShare(verse) },
                        onAddToWidget = { requestAddWidget(verse.id) },
                        onSetAsWallpaper = { setVerseAsWallpaper(verse, cardBackground) }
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
private fun LibraryPhotoVerseCard(
    verse: Verse,
    background: WallpaperBackground,
    isNarrow: Boolean,
    isFavourite: Boolean,
    isSettingWallpaper: Boolean,
    onToggleFavourite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onAddToWidget: () -> Unit,
    onSetAsWallpaper: () -> Unit
) {
    val theme = LocalAppTheme.current
    val textSize = LocalTextSize.current
    val photoRes = background.drawableRes

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(theme.gradientStart, theme.gradientEnd)))
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = background.label,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x990B101A),
                                    Color(0xAD0B101A),
                                    Color(0xD60B101A)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isNarrow) 13.dp else 16.dp, vertical = 15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x55000000),
                        border = BorderStroke(1.dp, Color(0x5CF5D793))
                    ) {
                        Text(
                            text = verse.topic.displayName.uppercase(),
                            color = Color(0xFFF5D793),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${verse.reference} • KJV",
                        color = Color(0xFFF5D793),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        textAlign = TextAlign.End,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(11.dp))

                Text(
                    text = "“${verse.text}”",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontSize = (textSize.verseFontSp - if (isNarrow) 2.5f else 1.5f).coerceAtLeast(14f).sp,
                    lineHeight = (textSize.lineHeightSp - if (isNarrow) 2.5f else 1f).coerceAtLeast(21f).sp
                )

                Spacer(modifier = Modifier.height(13.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x5C000000),
                    border = BorderStroke(1.dp, Color(0x3DFFFFFF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CardReadingAction(
                            icon = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            label = if (isFavourite) "Saved" else "Save",
                            tint = if (isFavourite) Color(0xFFF5D793) else Color.White,
                            onClick = onToggleFavourite
                        )
                        CardReadingAction(
                            icon = Icons.Filled.ContentCopy,
                            label = "Copy",
                            tint = Color.White,
                            onClick = onCopy
                        )
                        CardReadingAction(
                            icon = Icons.Filled.Share,
                            label = "Share",
                            tint = Color.White,
                            onClick = onShare
                        )
                    }
                }

                Spacer(modifier = Modifier.height(9.dp))

                // Responsive 1-tap Add Widget + Set Wallpaper buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onAddToWidget,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        color = Color(0xE63A2212),
                        border = BorderStroke(1.dp, Color(0x8CF5D793))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Widgets,
                                contentDescription = "Add Widget",
                                tint = Color(0xFFF5D793),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add Widget",
                                color = Color.White,
                                fontSize = if (isNarrow) 10.5.sp else 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        onClick = onSetAsWallpaper,
                        enabled = !isSettingWallpaper,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(50),
                        color = Color(0xCCFAF6EE),
                        border = BorderStroke(1.dp, Color(0xFFE2D5BE))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Wallpaper,
                                contentDescription = "Set Wallpaper",
                                tint = Color(0xFF2B2118),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isSettingWallpaper) "Setting…" else "Set Wallpaper",
                                color = Color(0xFF2B2118),
                                fontSize = if (isNarrow) 10.5.sp else 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardReadingAction(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 5.dp),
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
private fun TopicFilterPill(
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
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

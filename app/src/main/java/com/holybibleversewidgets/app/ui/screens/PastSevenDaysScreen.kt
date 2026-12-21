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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import java.time.format.DateTimeFormatter

private fun widgetSizeLabel(size: WidgetSize): String = when (size) {
    WidgetSize.SMALL -> "Small (2×1)"
    WidgetSize.SQUARE -> "Square (2×2)"
    WidgetSize.BANNER -> "Banner (4×1)"
    WidgetSize.WIDE_STRIP -> "Wide Strip (5×1)"
    WidgetSize.MEDIUM -> "Medium (4×2)"
    WidgetSize.LARGE -> "Large (4×3)"
}

private val pastSevenPhotoBgs = listOf(
    WallpaperBackground.JESUS_SHEPHERD,
    WallpaperBackground.JESUS_LIGHT,
    WallpaperBackground.ANCIENT_PAPYRUS,
    WallpaperBackground.ANCIENT_JERUSALEM,
    WallpaperBackground.ANCIENT_TEMPLE,
    WallpaperBackground.ANCIENT_JUDEA,
    WallpaperBackground.ANCIENT_COURTYARD
)

@Composable
fun PastSevenDaysContent(
    favouriteIds: Set<Int>,
    onToggleFavourite: (Int) -> Unit,
    onCopy: (Verse) -> Unit,
    onWallpaper: (Verse) -> Unit,
    onShare: (Verse) -> Unit,
    onPinVerseForWidget: (Int) -> Unit = {}
) {
    val theme = LocalAppTheme.current
    val textSize = LocalTextSize.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val entries = remember { VerseRepository.getPastSevenDays() }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d") }
    var widgetPickerVerse by remember { mutableStateOf<Verse?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeaderLabel(
            text = "Past 7 Days",
            trailingText = "Daily Old Testament KJV"
        )

        entries.forEachIndexed { index, (date, verse) ->
            val dayLabel = when (index) {
                0 -> "Today • ${date.format(dateFormatter)}"
                1 -> "Yesterday • ${date.format(dateFormatter)}"
                else -> "$index days ago • ${date.format(dateFormatter)}"
            }
            val bg = pastSevenPhotoBgs[index % pastSevenPhotoBgs.size]
            val isFav = verse.id in favouriteIds

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF141821)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isCompact = maxWidth < 340.dp
                    val cardPadH = if (isCompact) 14.dp else 18.dp
                    val verseSizeSp = (textSize.verseFontSp - if (isCompact) 2f else 1f).coerceIn(14f, 22f)
                    val lineHeightSp = (verseSizeSp * 1.45f)

                    Box(modifier = Modifier.fillMaxWidth()) {
                        bg.drawableRes?.let { resId ->
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = bg.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0xB80A0E16),
                                            Color(0x990A0E16),
                                            Color(0xCC0A0E16)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = cardPadH, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0x66000000),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, Color(0x55F5D793))
                                ) {
                                    Text(
                                        text = dayLabel,
                                        color = Color(0xFFF5D793),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    onClick = { onToggleFavourite(verse.id) },
                                    color = Color(0x55000000),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Save verse",
                                        tint = if (isFav) Color(0xFFFF6B6B) else Color.White,
                                        modifier = Modifier
                                            .padding(7.dp)
                                            .size(18.dp)
                                    )
                                }
                            }

                            Text(
                                text = "“${verse.text}”",
                                color = Color.White,
                                fontFamily = FontFamily.Serif,
                                fontSize = verseSizeSp.sp,
                                lineHeight = lineHeightSp.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            )

                            Text(
                                text = "${verse.reference} • KJV",
                                color = Color(0xFFF5D793),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PastDayActionChip(
                                    icon = Icons.Filled.Widgets,
                                    label = "Add Widget",
                                    accent = true,
                                    onClick = { widgetPickerVerse = verse }
                                )
                                PastDayActionChip(
                                    icon = Icons.Filled.Wallpaper,
                                    label = "Wallpaper",
                                    accent = false,
                                    onClick = {
                                        scope.launch {
                                            val applied = withContext(Dispatchers.IO) {
                                                val bmp = WallpaperRenderer.renderWallpaper(
                                                    context = context,
                                                    verse = verse,
                                                    theme = theme,
                                                    aspectRatio = WallpaperAspectRatio.PHONE_9_16,
                                                    background = bg,
                                                    pattern = WallpaperPattern.DOUBLE_FRAME,
                                                    showAppName = true
                                                )
                                                val ok = WallpaperHelper.applyWallpaper(context, bmp, WallpaperTarget.BOTH)
                                                bmp.recycle()
                                                ok
                                            }
                                            if (applied.isSuccess) {
                                                Toast.makeText(
                                                    context,
                                                    "Wallpaper set with ${verse.reference}",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            } else {
                                                onWallpaper(verse)
                                            }
                                        }
                                    }
                                )
                                PastDayActionChip(
                                    icon = Icons.Filled.Share,
                                    label = "Share HD",
                                    accent = false,
                                    onClick = { onShare(verse) }
                                )
                                PastDayActionChip(
                                    icon = Icons.Filled.ContentCopy,
                                    label = "Copy",
                                    accent = false,
                                    onClick = { onCopy(verse) }
                                )
                            }
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
    }

    widgetPickerVerse?.let { chosenVerse ->
        AlertDialog(
            onDismissRequest = { widgetPickerVerse = null },
            containerColor = theme.surface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Add ${chosenVerse.reference} to Widget",
                    color = theme.textPrimary,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose any freely resizable widget size. Your widget will display this verse today and auto-refresh daily.",
                        color = theme.textSecondary,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                    WidgetSize.entries.forEach { size ->
                        Surface(
                            onClick = {
                                onPinVerseForWidget(chosenVerse.id)
                                val launched = WidgetUpdater.requestPinWidget(context, size)
                                Toast.makeText(
                                    context,
                                    if (launched) {
                                        "Pinning ${widgetSizeLabel(size)} widget with ${chosenVerse.reference}"
                                    } else {
                                        "Widget updated with ${chosenVerse.reference}"
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                                widgetPickerVerse = null
                            },
                            color = theme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, theme.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = widgetSizeLabel(size),
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "Add +",
                                    color = theme.accent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { widgetPickerVerse = null }) {
                    Text("Close", color = theme.accent)
                }
            }
        )
    }
}

@Composable
private fun PastDayActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (accent) Color(0xFFD4A24C) else Color(0x59000000),
        shape = RoundedCornerShape(50),
        border = if (accent) null else BorderStroke(1.dp, Color(0x44FFFFFF))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (accent) Color(0xFF1A1205) else Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                color = if (accent) Color(0xFF1A1205) else Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

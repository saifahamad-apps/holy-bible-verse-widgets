package com.holybibleversewidgets.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.WidgetStyle
import com.holybibleversewidgets.app.model.WidgetStyleCategory
import com.holybibleversewidgets.app.ui.theme.LocalAppTheme
import com.holybibleversewidgets.app.ui.theme.LocalTextSize
import com.holybibleversewidgets.app.widget.WidgetSize
import kotlin.math.PI
import kotlin.math.sin

/**
 * Persistent top header rendered on every tab.
 * - Adapts automatically to narrow (320dp-360dp) phones and large system font scales so the
 *   title, Streak pill, and animated gold-shimmer Tip pill never overlap or clip.
 * - Tip pill uses a VSYNC Choreographer frame loop (`withFrameNanos`) so the bright gold shimmer
 *   and pulsing outer glow ALWAYS animate smoothly on real phones.
 */
@Composable
fun AppTopHeader(
    currentStreak: Int,
    onOpenTip: () -> Unit,
    musicEnabled: Boolean = false,
    onToggleMusic: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val safeStreak = currentStreak.coerceAtLeast(1)

    // VSYNC-driven continuous animation (immune to Android Animator Duration Scale = 0)
    var shimmerProgress by remember { mutableFloatStateOf(-0.4f) }
    var glowPulse by remember { mutableFloatStateOf(0.75f) }

    LaunchedEffect(Unit) {
        val startNanos = withFrameNanos { it }
        while (true) {
            withFrameNanos { frameNanos ->
                val elapsedMs = (frameNanos - startNanos) / 1_000_000.0
                val sweepFrac = ((elapsedMs % 1650.0) / 1650.0).toFloat()
                shimmerProgress = -0.45f + sweepFrac * 1.90f
                val pulseRad = (elapsedMs / 1350.0) * 2.0 * PI
                glowPulse = (0.5f + 0.5f * sin(pulseRad)).toFloat()
            }
        }
    }

    val heartScale = 0.96f + 0.22f * glowPulse
    val pillShape = RoundedCornerShape(50)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(theme.background)
            .statusBarsPadding()
    ) {
        val isNarrow = maxWidth < 360.dp
        val streakLabel = when {
            isNarrow -> "${safeStreak}d"
            safeStreak == 1 -> "1 day"
            else -> "$safeStreak days"
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = if (isNarrow) 10.dp else 14.dp,
                    end = if (isNarrow) 8.dp else 10.dp,
                    top = 8.dp,
                    bottom = 6.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Holy Bible Verse",
                    color = theme.textPrimary,
                    fontFamily = FontFamily.Serif,
                    fontSize = if (isNarrow) 15.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Old Testament • KJV",
                    color = theme.textSecondary,
                    fontSize = if (isNarrow) 10.sp else 11.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(if (isNarrow) 3.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1-tap Peaceful Background Music toggle
                Surface(
                    onClick = onToggleMusic,
                    shape = pillShape,
                    color = if (musicEnabled) theme.primary else theme.surfaceVariant,
                    border = BorderStroke(1.dp, if (musicEnabled) theme.primary else theme.border)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = if (isNarrow) 7.dp else 8.dp, vertical = 5.5.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (musicEnabled) Icons.Filled.MusicNote else Icons.Filled.MusicOff,
                            contentDescription = if (musicEnabled) "Mute background music" else "Play background music",
                            tint = if (musicEnabled) theme.onPrimary else theme.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                // Cream streak pill
                Surface(
                    shape = pillShape,
                    color = theme.surfaceVariant,
                    border = BorderStroke(1.dp, theme.border)
                ) {
                    Row(
                        modifier = Modifier.padding(
                            horizontal = if (isNarrow) 7.dp else 9.dp,
                            vertical = 5.dp
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = "Reading streak",
                            tint = theme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = streakLabel,
                            color = theme.textPrimary,
                            fontSize = if (isNarrow) 10.5.sp else 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Padded container so the pulsing outer gold glow is NEVER clipped by parent bounds
                Box(
                    modifier = Modifier.padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val outerPad = 4.dp.toPx()
                        val innerPad = 1.8.dp.toPx()
                        val outerCorner = (size.height + outerPad * 2f) / 2f
                        val innerCorner = (size.height + innerPad * 2f) / 2f

                        drawRoundRect(
                            color = Color(0xFFFFCA28).copy(alpha = 0.22f + 0.30f * glowPulse),
                            topLeft = Offset(-outerPad, -outerPad),
                            size = Size(size.width + outerPad * 2f, size.height + outerPad * 2f),
                            cornerRadius = CornerRadius(outerCorner, outerCorner)
                        )
                        drawRoundRect(
                            color = Color(0xFFFFE57F).copy(alpha = 0.35f + 0.40f * glowPulse),
                            topLeft = Offset(-innerPad, -innerPad),
                            size = Size(size.width + innerPad * 2f, size.height + innerPad * 2f),
                            cornerRadius = CornerRadius(innerCorner, innerCorner)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(pillShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFF3A2212),
                                        Color(0xFF5D391A),
                                        Color(0xFF3A2212)
                                    )
                                )
                            )
                            .clickable(onClick = onOpenTip)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isNarrow) 9.dp else 11.dp,
                                vertical = 5.5.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Leave a Tip",
                                tint = Color(0xFFFFE082),
                                modifier = Modifier
                                    .size(13.dp)
                                    .graphicsLayer(scaleX = heartScale, scaleY = heartScale)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tip",
                                color = Color.White,
                                fontSize = if (isNarrow) 11.sp else 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            if (w > 0f && h > 0f) {
                                val centerX = shimmerProgress * w
                                val halfBeam = w * 0.36f
                                val shimmerBrush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0x88FFD54F),
                                        Color(0xF2FFFDF0),
                                        Color(0x88FFD54F),
                                        Color.Transparent
                                    ),
                                    start = Offset(centerX - halfBeam, 0f),
                                    end = Offset(centerX + halfBeam, h)
                                )
                                drawRect(brush = shimmerBrush)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .border(
                                    width = 1.4.dp,
                                    color = Color(0xFFFFDF73).copy(alpha = 0.65f + 0.35f * glowPulse),
                                    shape = pillShape
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Small uppercase gold-brown section label with wide letter spacing.
 * Left label uses weight(1f) so trailingText NEVER squeezes into vertical letter-by-letter wrapping.
 */
@Composable
fun SectionHeaderLabel(
    text: String,
    trailingText: String? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text.uppercase(),
            color = theme.primary,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (trailingText != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = trailingText,
                color = theme.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.wrapContentWidth()
            )
        }
    }
}

/**
 * Pale-cream segmented control container with elevated white active pill.
 */
@Composable
fun StyledSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = theme.surfaceVariant,
        border = BorderStroke(1.dp, theme.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                Surface(
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(11.dp),
                    color = if (isSelected) theme.surface else Color.Transparent,
                    shadowElevation = if (isSelected) 2.dp else 0.dp
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) theme.textPrimary else theme.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Primary solid dark-brown pill button with white text (high-contrast across all themes).
 */
@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false
) {
    val theme = LocalAppTheme.current
    val container = if (theme.isDark) theme.primary else theme.textPrimary
    val content = if (theme.isDark) theme.onPrimary else Color.White

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
            disabledContainerColor = container.copy(alpha = 0.45f),
            disabledContentColor = content.copy(alpha = 0.7f)
        ),
        contentPadding = if (compact) {
            PaddingValues(horizontal = 10.dp, vertical = 7.dp)
        } else {
            PaddingValues(horizontal = 14.dp, vertical = 10.dp)
        },
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(if (compact) 14.dp else 16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        }
        Text(
            text = text,
            fontSize = if (compact) 11.5.sp else 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Secondary pale-cream pill button with dark-brown text and warm-beige border.
 */
@Composable
fun SecondaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    compact: Boolean = false
) {
    val theme = LocalAppTheme.current
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = theme.surfaceVariant,
        contentColor = theme.textPrimary,
        border = BorderStroke(1.dp, theme.border)
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 10.dp else 14.dp,
                vertical = if (compact) 7.dp else 10.dp
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = theme.textPrimary,
                    modifier = Modifier.size(if (compact) 14.dp else 16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text,
                color = theme.textPrimary,
                fontSize = if (compact) 11.5.sp else 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VerseCard(
    verse: Verse,
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onCopy: () -> Unit,
    @Suppress("UNUSED_PARAMETER") onWallpaper: () -> Unit = {},
    onShare: () -> Unit,
    headerLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val textSize = LocalTextSize.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = theme.surface),
        border = BorderStroke(1.dp, theme.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (headerLabel != null) {
                    Text(
                        text = headerLabel,
                        color = theme.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                TopicBadge(label = verse.topic.displayName)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "“${verse.text}”",
                color = theme.textPrimary,
                fontFamily = FontFamily.Serif,
                fontSize = (textSize.verseFontSp - 1.5f).sp,
                lineHeight = (textSize.lineHeightSp - 1f).sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${verse.reference}  •  KJV",
                color = theme.accent,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = theme.border.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(5.dp))

            VerseActionRow(
                isFavourite = isFavourite,
                onToggleFavourite = onToggleFavourite,
                onCopy = onCopy,
                onShare = onShare
            )
        }
    }
}

@Composable
fun TopicBadge(label: String) {
    val theme = LocalAppTheme.current
    Surface(
        shape = RoundedCornerShape(50),
        color = theme.surfaceVariant,
        border = BorderStroke(1.dp, theme.border.copy(alpha = 0.8f))
    ) {
        Text(
            text = label.uppercase(),
            color = theme.primary,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun VerseActionRow(
    isFavourite: Boolean,
    onToggleFavourite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    val theme = LocalAppTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ActionPillItem(
            icon = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = if (isFavourite) "Remove favourite" else "Save favourite",
            tint = if (isFavourite) theme.primary else theme.textSecondary,
            label = if (isFavourite) "Saved" else "Save",
            onClick = onToggleFavourite
        )
        ActionPillItem(
            icon = Icons.Filled.ContentCopy,
            contentDescription = "Copy verse",
            tint = theme.textSecondary,
            label = "Copy",
            onClick = onCopy
        )
        ActionPillItem(
            icon = Icons.Filled.Share,
            contentDescription = "Share verse",
            tint = theme.textSecondary,
            label = "Share",
            onClick = onShare
        )
    }
}

@Composable
private fun ActionPillItem(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    label: String,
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
            contentDescription = contentDescription,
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

/**
 * Live 4-size Home-Screen Widget preview grid shared by Today > Widgets studio (with Add buttons)
 * and Settings > Widget Live Preview (view-only when onAddWidget == null).
 * Automatically stacks Small & Square vertically on ultra-narrow screens (< 330dp) so cards never cramp.
 */
@Composable
fun WidgetSizesLivePreviewGrid(
    verse: Verse,
    selectedWidgetStyle: WidgetStyle,
    onAddWidget: ((WidgetSize) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val stackTopPair = maxWidth < 330.dp

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (stackTopPair) {
                WidgetSizePreviewCard(
                    sizeTitle = "Small (2×1)",
                    addButtonLabel = "Add Small Widget",
                    verse = verse,
                    widgetStyle = selectedWidgetStyle,
                    minHeight = 104.dp,
                    sizeTier = 0,
                    showTopic = false,
                    onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.SMALL) } },
                    modifier = Modifier.fillMaxWidth()
                )
                WidgetSizePreviewCard(
                    sizeTitle = "Square (2×2)",
                    addButtonLabel = "Add Square Widget",
                    verse = verse,
                    widgetStyle = selectedWidgetStyle,
                    minHeight = 136.dp,
                    sizeTier = 1,
                    showTopic = true,
                    onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.SQUARE) } },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WidgetSizePreviewCard(
                        sizeTitle = "Small (2×1)",
                        addButtonLabel = "Add Small",
                        verse = verse,
                        widgetStyle = selectedWidgetStyle,
                        minHeight = 108.dp,
                        sizeTier = 0,
                        showTopic = false,
                        onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.SMALL) } },
                        modifier = Modifier.weight(1f)
                    )
                    WidgetSizePreviewCard(
                        sizeTitle = "Square (2×2)",
                        addButtonLabel = "Add Square",
                        verse = verse,
                        widgetStyle = selectedWidgetStyle,
                        minHeight = 144.dp,
                        sizeTier = 1,
                        showTopic = true,
                        onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.SQUARE) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            WidgetSizePreviewCard(
                sizeTitle = "Banner Strip (4×1)",
                addButtonLabel = "Add 4×1 Banner Widget",
                verse = verse,
                widgetStyle = selectedWidgetStyle,
                minHeight = 86.dp,
                sizeTier = 0,
                showTopic = false,
                onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.BANNER) } },
                modifier = Modifier.fillMaxWidth()
            )
            WidgetSizePreviewCard(
                sizeTitle = "Wide Strip (5×1)",
                addButtonLabel = "Add 5×1 Wide Strip",
                verse = verse,
                widgetStyle = selectedWidgetStyle,
                minHeight = 86.dp,
                sizeTier = 0,
                showTopic = false,
                onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.WIDE_STRIP) } },
                modifier = Modifier.fillMaxWidth()
            )
            WidgetSizePreviewCard(
                sizeTitle = "Medium (4×2)",
                addButtonLabel = "Add Medium Widget",
                verse = verse,
                widgetStyle = selectedWidgetStyle,
                minHeight = 126.dp,
                sizeTier = 2,
                showTopic = true,
                onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.MEDIUM) } },
                modifier = Modifier.fillMaxWidth()
            )
            WidgetSizePreviewCard(
                sizeTitle = "Large (4×3)",
                addButtonLabel = "Add Large Widget",
                verse = verse,
                widgetStyle = selectedWidgetStyle,
                minHeight = 166.dp,
                sizeTier = 3,
                showTopic = true,
                onAddClick = onAddWidget?.let { cb -> { cb(WidgetSize.LARGE) } },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun WidgetSizePreviewCard(
    sizeTitle: String,
    verse: Verse,
    widgetStyle: WidgetStyle,
    minHeight: Dp,
    sizeTier: Int,
    showTopic: Boolean,
    addButtonLabel: String = "Add Widget",
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val theme = LocalAppTheme.current
    val photoRes = widgetStyle.drawableRes
    val isAncientPhoto = photoRes != null && widgetStyle.category == WidgetStyleCategory.ANCIENT
    val isDarkStyle = photoRes != null ||
        widgetStyle == WidgetStyle.SACRED_NIGHT_GOLD ||
        (widgetStyle == WidgetStyle.CLASSIC_THEME && theme.isDark)

    val textColor = if (isDarkStyle) Color.White else theme.textPrimary
    val refColor = if (isDarkStyle) Color(0xFFF5D793) else theme.accent
    val subColor = if (isDarkStyle) Color(0xCCFFFFFF) else theme.textSecondary

    val len = verse.text.length
    val autoSp = when (sizeTier) {
        0 -> when {
            len > 170 -> 8.5f
            len > 120 -> 9.5f
            len > 80 -> 10.5f
            else -> 11.5f
        }
        1 -> when {
            len > 170 -> 9.5f
            len > 120 -> 10.5f
            len > 80 -> 11.5f
            else -> 12.5f
        }
        2 -> when {
            len > 170 -> 11f
            len > 120 -> 12f
            else -> 13f
        }
        else -> when {
            len > 170 -> 12.5f
            len > 120 -> 13.5f
            else -> 15f
        }
    }

    val bgBrush = when (widgetStyle) {
        WidgetStyle.ROYAL_PARCHMENT -> Brush.linearGradient(
            listOf(Color(0xFFFDF8EC), Color(0xFFECE0C8))
        )
        WidgetStyle.GLASS_SANCTUARY -> Brush.linearGradient(
            listOf(theme.surface.copy(alpha = 0.94f), theme.surfaceVariant.copy(alpha = 0.92f))
        )
        WidgetStyle.MINIMAL_EDITORIAL -> Brush.linearGradient(
            listOf(theme.surface, theme.background)
        )
        WidgetStyle.SACRED_NIGHT_GOLD -> Brush.linearGradient(
            listOf(Color(0xFF101828), Color(0xFF1E2D45))
        )
        else -> Brush.linearGradient(
            listOf(theme.gradientStart, theme.gradientEnd)
        )
    }

    Column(modifier = modifier) {
        Text(
            text = sizeTitle.uppercase(),
            color = theme.primary,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.9.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, theme.border, RoundedCornerShape(16.dp))
                .background(bgBrush)
                .let { base -> if (onAddClick != null) base.clickable(onClick = onAddClick) else base }
        ) {
            if (photoRes != null) {
                Image(
                    painter = painterResource(id = photoRes),
                    contentDescription = widgetStyle.label,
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
                                    listOf(Color(0x9E1C120A), Color(0xBD160E08))
                                } else {
                                    listOf(Color(0x990B101A), Color(0xB30B101A))
                                }
                            )
                        )
                )
            }

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(5.dp)
                    .border(
                        width = 0.8.dp,
                        color = if (isDarkStyle) Color(0x55F5D793) else theme.accent.copy(alpha = 0.30f),
                        shape = RoundedCornerShape(12.dp)
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (showTopic) {
                    Text(
                        text = verse.topic.displayName.uppercase(),
                        color = refColor,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    text = "“${verse.text}”",
                    color = textColor,
                    fontFamily = FontFamily.Serif,
                    fontSize = autoSp.sp,
                    lineHeight = (autoSp * 1.30f).sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "${verse.reference} • KJV",
                    color = refColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (sizeTier >= 3) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "HOLY BIBLE VERSE WIDGETS",
                        color = subColor,
                        fontSize = 8.sp,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
            }
        }

        if (onAddClick != null) {
            Spacer(modifier = Modifier.height(5.dp))
            PrimaryPillButton(
                text = addButtonLabel,
                icon = Icons.Filled.Add,
                compact = true,
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

package com.holybibleversewidgets.app.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.WallpaperAspectRatio
import com.holybibleversewidgets.app.model.WallpaperBackground
import com.holybibleversewidgets.app.model.WallpaperPattern
import kotlin.math.min

object WallpaperRenderer {

    /**
     * Renders a clean, frameless HD wallpaper with only the artwork/background and verse typography.
     * No decorative lines, hairlines, frames, or borders are drawn.
     */
    fun renderWallpaper(
        context: Context,
        verse: Verse,
        theme: AppTheme,
        aspectRatio: WallpaperAspectRatio,
        background: WallpaperBackground = WallpaperBackground.JESUS_SHEPHERD,
        @Suppress("UNUSED_PARAMETER") pattern: WallpaperPattern = WallpaperPattern.DOUBLE_FRAME,
        showAppName: Boolean = true,
        scaleFactor: Float = 1.0f
    ): Bitmap {
        val metrics = context.resources.displayMetrics
        val screenW = metrics.widthPixels
        val screenH = metrics.heightPixels
        // The launcher scales a wallpaper bitmap up to the system's desired
        // wallpaper size (for the home-screen parallax effect). A fixed
        // 1080x1920 bitmap is therefore zoomed and cropped on taller phones
        // and tablets, cutting the verse text off at the edges. So the phone
        // wallpaper is rendered at the desired size, and the text is laid
        // out inside the screen-sized region the user actually sees.
        val isPhoneWallpaper = aspectRatio == WallpaperAspectRatio.PHONE_9_16
        val wm = WallpaperManager.getInstance(context)
        val desiredW = wm.desiredMinimumWidth.takeIf { it > 0 } ?: screenW
        val desiredH = wm.desiredMinimumHeight.takeIf { it > 0 } ?: screenH
        val targetW = if (isPhoneWallpaper) {
            desiredW.coerceIn(screenW, 2560)
        } else {
            aspectRatio.widthPx
        }
        val targetH = if (isPhoneWallpaper) {
            desiredH.coerceIn(screenH, 3200)
        } else {
            aspectRatio.heightPx
        }
        val width = (targetW * scaleFactor).toInt().coerceAtLeast(360)
        val height = (targetH * scaleFactor).toInt().coerceAtLeast(360)
        // The part of the bitmap the user sees on screen (centred). For a
        // phone wallpaper this is one screen wide; the extra width is only
        // the parallax scroll area. Text is laid out inside this region so
        // it can never be cropped by the launcher.
        val visW = if (isPhoneWallpaper) min(width, (screenW * scaleFactor).toInt()) else width
        val visH = if (isPhoneWallpaper) min(height, (screenH * scaleFactor).toInt()) else height
        val visLeft = (width - visW) / 2
        val visTop = (height - visH) / 2
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val preferredResId = if (visW > visH && background.wideDrawableRes != null) {
            background.wideDrawableRes
        } else {
            background.drawableRes
        }
        val photoBitmap = preferredResId?.let { resId ->
            runCatching { BitmapFactory.decodeResource(context.resources, resId) }.getOrNull()
        }
        val isPhoto = photoBitmap != null

        if (photoBitmap != null) {
            drawCenterCrop(canvas, photoBitmap, width, height)
            photoBitmap.recycle()

            val scrimColors = if (background.placeTextUpper) {
                intArrayOf(
                    Color.argb(185, 10, 14, 22),
                    Color.argb(110, 10, 14, 22),
                    Color.argb(32, 10, 14, 22),
                    Color.argb(125, 10, 14, 22)
                )
            } else {
                intArrayOf(
                    Color.argb(115, 10, 14, 22),
                    Color.argb(135, 10, 14, 22),
                    Color.argb(135, 10, 14, 22),
                    Color.argb(150, 10, 14, 22)
                )
            }
            val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, height.toFloat(),
                    scrimColors, floatArrayOf(0f, 0.45f, 0.75f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrimPaint)
        } else {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width * 0.25f, height.toFloat(),
                    theme.gradientStartHex.toInt(), theme.gradientEndHex.toInt(),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        }

        val textColor = if (isPhoto) Color.WHITE else theme.textPrimaryHex.toInt()
        val secondaryColor = if (isPhoto) Color.argb(215, 255, 255, 255) else theme.textSecondaryHex.toInt()
        val accentColor = if (isPhoto) Color.rgb(245, 215, 147) else theme.accentHex.toInt()

        val isLandscape = visW > visH
        val horizontalMargin = if (isLandscape) visW * 0.17f else visW * 0.12f
        val contentWidth = (visW - horizontalMargin * 2).toInt().coerceAtLeast(200)
        val baseUnit = min(visW, visH).toFloat()
        val lengthFactor = when {
            verse.text.length > 210 -> 0.037f
            verse.text.length > 150 -> 0.043f
            verse.text.length > 95 -> 0.050f
            else -> 0.056f
        }
        val verseTextSize = baseUnit * lengthFactor

        val versePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textColor
            textSize = verseTextSize
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            if (isPhoto) setShadowLayer(baseUnit * 0.012f, 0f, baseUnit * 0.003f, Color.argb(175, 0, 0, 0))
        }

        val quotedText = "“${verse.text}”"
        val verseLayout = StaticLayout.Builder
            .obtain(quotedText, 0, quotedText.length, versePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(verseTextSize * 0.26f, 1.0f)
            .setIncludePad(false)
            .build()

        val topicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseUnit * 0.022f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.22f
            textAlign = Paint.Align.CENTER
        }

        val refPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = baseUnit * 0.030f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            if (isPhoto) setShadowLayer(baseUnit * 0.010f, 0f, baseUnit * 0.002f, Color.argb(165, 0, 0, 0))
        }

        val kjvPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColor
            textSize = baseUnit * 0.018f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            letterSpacing = 0.14f
            textAlign = Paint.Align.CENTER
        }

        val sectionGap = baseUnit * 0.040f
        val totalBlockHeight = topicPaint.textSize + sectionGap + verseLayout.height + sectionGap + refPaint.textSize + baseUnit * 0.04f
        val anchorRatio = when {
            isLandscape -> 0.42f
            isPhoto && background.placeTextUpper -> 0.22f
            else -> 0.46f
        }
        val minTop = visTop + if (isLandscape) visH * 0.12f else visH * 0.14f
        val blockTop = (visTop + (visH - totalBlockHeight) * anchorRatio).coerceAtLeast(minTop)

        val textCenterX = visLeft + visW * 0.5f
        val topicY = blockTop + topicPaint.textSize
        canvas.drawText(verse.topic.displayName.uppercase(), textCenterX, topicY, topicPaint)

        val verseTop = topicY + sectionGap
        canvas.save()
        canvas.translate(visLeft + horizontalMargin, verseTop)
        verseLayout.draw(canvas)
        canvas.restore()

        val refY = verseTop + verseLayout.height + sectionGap + refPaint.textSize * 0.4f
        canvas.drawText(verse.reference, textCenterX, refY, refPaint)
        canvas.drawText("KING JAMES VERSION", textCenterX, refY + baseUnit * 0.035f, kjvPaint)

        if (showAppName) {
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = secondaryColor
                alpha = 205
                textSize = baseUnit * 0.020f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                letterSpacing = 0.10f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("Holy Bible Verse Widgets", textCenterX, visTop + visH - visH * 0.065f, brandPaint)
        }

        return bitmap
    }

    private fun drawCenterCrop(canvas: Canvas, src: Bitmap, dstW: Int, dstH: Int) {
        val srcRatio = src.width.toFloat() / src.height.toFloat()
        val dstRatio = dstW.toFloat() / dstH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val newW = (src.height * dstRatio).toInt()
            val left = (src.width - newW) / 2
            Rect(left, 0, left + newW, src.height)
        } else {
            val newH = (src.width / dstRatio).toInt()
            val top = (src.height - newH) / 2
            Rect(0, top, src.width, top + newH)
        }
        canvas.drawBitmap(src, srcRect, Rect(0, 0, dstW, dstH), Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG))
    }
}

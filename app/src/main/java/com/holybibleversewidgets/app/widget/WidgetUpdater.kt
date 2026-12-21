package com.holybibleversewidgets.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.util.TypedValue
import android.widget.RemoteViews
import com.holybibleversewidgets.app.MainActivity
import com.holybibleversewidgets.app.R
import com.holybibleversewidgets.app.data.AppPreferences
import com.holybibleversewidgets.app.data.VerseRepository
import com.holybibleversewidgets.app.model.AppTheme
import com.holybibleversewidgets.app.model.Verse
import com.holybibleversewidgets.app.model.WidgetStyle
import com.holybibleversewidgets.app.model.WidgetStyleCategory
import java.time.LocalDate

enum class WidgetSize(val layoutResId: Int, val bgWidth: Int, val bgHeight: Int) {
    SMALL(R.layout.widget_small, 360, 160),
    SQUARE(R.layout.widget_square, 320, 320),
    BANNER(R.layout.widget_small, 560, 150),
    WIDE_STRIP(R.layout.widget_small, 680, 150),
    MEDIUM(R.layout.widget_medium, 560, 260),
    LARGE(R.layout.widget_large, 560, 420)
}

object WidgetUpdater {

    private fun resolveWidgetVerse(state: com.holybibleversewidgets.app.data.AppSettingsState): Verse {
        val todayIso = LocalDate.now().toString()
        val pinnedId = state.pinnedVerseId
        return if (pinnedId != null && state.pinnedVerseDate == todayIso) {
            VerseRepository.getVerseById(pinnedId)
        } else {
            VerseRepository.getVerseForDate()
        }
    }

    fun updateAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val state = AppPreferences(appContext).state.value
        val verse = resolveWidgetVerse(state)
        val manager = AppWidgetManager.getInstance(appContext)

        updateProvider(appContext, manager, SmallVerseWidgetProvider::class.java, WidgetSize.SMALL, verse, state.selectedTheme, state.widgetStyle)
        updateProvider(appContext, manager, SquareVerseWidgetProvider::class.java, WidgetSize.SQUARE, verse, state.selectedTheme, state.widgetStyle)
        updateProvider(appContext, manager, BannerVerseWidgetProvider::class.java, WidgetSize.BANNER, verse, state.selectedTheme, state.widgetStyle)
        updateProvider(appContext, manager, WideStripVerseWidgetProvider::class.java, WidgetSize.WIDE_STRIP, verse, state.selectedTheme, state.widgetStyle)
        updateProvider(appContext, manager, MediumVerseWidgetProvider::class.java, WidgetSize.MEDIUM, verse, state.selectedTheme, state.widgetStyle)
        updateProvider(appContext, manager, LargeVerseWidgetProvider::class.java, WidgetSize.LARGE, verse, state.selectedTheme, state.widgetStyle)
    }

    fun updateWidgetsForIds(
        context: Context,
        manager: AppWidgetManager,
        appWidgetIds: IntArray,
        size: WidgetSize
    ) {
        if (appWidgetIds.isEmpty()) return
        val appContext = context.applicationContext
        val state = AppPreferences(appContext).state.value
        val verse = resolveWidgetVerse(state)
        for (id in appWidgetIds) {
            val (wPx, hPx) = resolveLivePixelSize(manager, id, size)
            val views = buildRemoteViews(appContext, size, verse, state.selectedTheme, state.widgetStyle, wPx, hPx)
            manager.updateAppWidget(id, views)
        }
    }

    private fun resolveLivePixelSize(manager: AppWidgetManager, widgetId: Int, size: WidgetSize): Pair<Int, Int> {
        val options = runCatching { manager.getAppWidgetOptions(widgetId) }.getOrNull()
        val minW = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0) ?: 0
        val maxH = options?.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0) ?: 0
        val wPx = if (minW > 40) (minW * 2.2f).toInt().coerceIn(220, 960) else size.bgWidth
        val hPx = if (maxH > 40) (maxH * 2.2f).toInt().coerceIn(130, 840) else size.bgHeight
        return wPx to hPx
    }

    fun requestPinWidget(context: Context, size: WidgetSize): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val providerClass = when (size) {
            WidgetSize.SMALL -> SmallVerseWidgetProvider::class.java
            WidgetSize.SQUARE -> SquareVerseWidgetProvider::class.java
            WidgetSize.BANNER -> BannerVerseWidgetProvider::class.java
            WidgetSize.WIDE_STRIP -> WideStripVerseWidgetProvider::class.java
            WidgetSize.MEDIUM -> MediumVerseWidgetProvider::class.java
            WidgetSize.LARGE -> LargeVerseWidgetProvider::class.java
        }
        return manager.requestPinAppWidget(ComponentName(context, providerClass), null, null)
    }

    private fun updateProvider(
        context: Context,
        manager: AppWidgetManager,
        providerClass: Class<*>,
        size: WidgetSize,
        verse: Verse,
        theme: AppTheme,
        widgetStyle: WidgetStyle
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        if (ids.isEmpty()) return
        for (id in ids) {
            val (wPx, hPx) = resolveLivePixelSize(manager, id, size)
            val views = buildRemoteViews(context, size, verse, theme, widgetStyle, wPx, hPx)
            manager.updateAppWidget(id, views)
        }
    }

    private fun computeAutoFitTextSp(verseText: String, size: WidgetSize): Float {
        val len = verseText.length
        return when (size) {
            WidgetSize.SMALL, WidgetSize.BANNER, WidgetSize.WIDE_STRIP -> when {
                len > 200 -> 7.5f
                len > 150 -> 8.5f
                len > 105 -> 9.5f
                len > 70 -> 10.5f
                else -> 11.5f
            }
            WidgetSize.SQUARE -> when {
                len > 200 -> 9f
                len > 150 -> 10f
                len > 105 -> 11f
                len > 70 -> 12f
                else -> 13.5f
            }
            WidgetSize.MEDIUM -> when {
                len > 200 -> 10.5f
                len > 150 -> 11.5f
                len > 105 -> 12.5f
                len > 70 -> 13.5f
                else -> 15f
            }
            WidgetSize.LARGE -> when {
                len > 200 -> 12.5f
                len > 150 -> 13.5f
                len > 105 -> 14.5f
                len > 70 -> 16f
                else -> 17.5f
            }
        }
    }

    private fun buildRemoteViews(
        context: Context,
        size: WidgetSize,
        verse: Verse,
        theme: AppTheme,
        widgetStyle: WidgetStyle,
        bgWidthPx: Int = size.bgWidth,
        bgHeightPx: Int = size.bgHeight
    ): RemoteViews {
        val views = RemoteViews(context.packageName, size.layoutResId)
        val isPhoto = widgetStyle.drawableRes != null
        val isDark = isPhoto || widgetStyle == WidgetStyle.SACRED_NIGHT_GOLD ||
            (widgetStyle == WidgetStyle.CLASSIC_THEME && theme.isDark)

        val bgBitmap = renderCardBackground(context, bgWidthPx, bgHeightPx, theme, widgetStyle)
        views.setImageViewBitmap(R.id.widget_bg, bgBitmap)

        val textColor = if (isDark) Color.WHITE else theme.textPrimaryHex.toInt()
        val accentColor = if (isDark) Color.rgb(245, 215, 147) else theme.accentHex.toInt()
        val secondaryColor = if (isDark) Color.argb(215, 255, 255, 255) else theme.textSecondaryHex.toInt()

        views.setTextViewText(R.id.widget_verse_text, "“${verse.text}”")
        views.setTextColor(R.id.widget_verse_text, textColor)
        views.setTextViewTextSize(
            R.id.widget_verse_text,
            TypedValue.COMPLEX_UNIT_SP,
            computeAutoFitTextSp(verse.text, size)
        )

        views.setTextViewText(R.id.widget_verse_ref, verse.reference)
        views.setTextColor(R.id.widget_verse_ref, accentColor)

        if (size != WidgetSize.SMALL && size != WidgetSize.BANNER && size != WidgetSize.WIDE_STRIP) {
            views.setTextViewText(R.id.widget_topic, verse.topic.displayName)
            views.setTextColor(R.id.widget_topic, accentColor)
        }
        if (size == WidgetSize.MEDIUM || size == WidgetSize.LARGE) {
            views.setTextColor(R.id.widget_brand, secondaryColor)
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            size.ordinal,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)
        return views
    }

    private fun renderCardBackground(
        context: Context,
        width: Int,
        height: Int,
        theme: AppTheme,
        widgetStyle: WidgetStyle
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val radius = 36f
        val rect = RectF(2f, 2f, width - 2f, height - 2f)

        val clipPath = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(clipPath)

        val resId = widgetStyle.drawableRes
        val isAncientPhoto = resId != null && widgetStyle.category == WidgetStyleCategory.ANCIENT
        val photo = resId?.let { runCatching { BitmapFactory.decodeResource(context.resources, it) }.getOrNull() }
        if (photo != null) {
            val srcRatio = photo.width.toFloat() / photo.height.toFloat()
            val dstRatio = width.toFloat() / height.toFloat()
            val srcRect = if (srcRatio > dstRatio) {
                val newW = (photo.height * dstRatio).toInt()
                val left = (photo.width - newW) / 2
                Rect(left, 0, left + newW, photo.height)
            } else {
                val newH = (photo.width / dstRatio).toInt()
                val top = ((photo.height - newH) * 0.35f).toInt().coerceAtLeast(0)
                Rect(0, top, photo.width, (top + newH).coerceAtMost(photo.height))
            }
            canvas.drawBitmap(photo, srcRect, Rect(0, 0, width, height), Paint(Paint.FILTER_BITMAP_FLAG))
            photo.recycle()

            val scrimColors = if (isAncientPhoto) {
                intArrayOf(
                    Color.argb(178, 28, 18, 10),
                    Color.argb(140, 28, 18, 10),
                    Color.argb(198, 22, 14, 8)
                )
            } else {
                intArrayOf(
                    Color.argb(185, 10, 14, 22),
                    Color.argb(145, 10, 14, 22),
                    Color.argb(195, 10, 14, 22)
                )
            }
            val scrim = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    scrimColors,
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), scrim)
        } else {
            val startColor = when (widgetStyle) {
                WidgetStyle.ROYAL_PARCHMENT -> Color.rgb(253, 248, 236)
                WidgetStyle.SACRED_NIGHT_GOLD -> Color.rgb(16, 24, 40)
                else -> theme.gradientStartHex.toInt()
            }
            val endColor = when (widgetStyle) {
                WidgetStyle.ROYAL_PARCHMENT -> Color.rgb(236, 224, 200)
                WidgetStyle.SACRED_NIGHT_GOLD -> Color.rgb(30, 45, 69)
                else -> theme.gradientEndHex.toInt()
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, width.toFloat(), height.toFloat(),
                    startColor,
                    endColor,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(rect, fillPaint)
        }
        canvas.restore()

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = when {
                isAncientPhoto -> Color.argb(150, 238, 201, 125)
                resId != null -> Color.argb(115, 245, 215, 147)
                else -> theme.borderHex.toInt()
            }
            strokeWidth = 3f
        }
        canvas.drawRoundRect(rect, radius, radius, borderPaint)
        return bitmap
    }
}

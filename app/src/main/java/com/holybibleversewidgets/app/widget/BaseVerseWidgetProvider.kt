package com.holybibleversewidgets.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.os.Bundle
import com.holybibleversewidgets.app.notifications.ReminderScheduler

abstract class BaseVerseWidgetProvider(private val size: WidgetSize) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetUpdater.updateWidgetsForIds(context, appWidgetManager, appWidgetIds, size)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        // Re-render smoothly whenever the user freely resizes the widget on their Home Screen
        WidgetUpdater.updateWidgetsForIds(context, appWidgetManager, intArrayOf(appWidgetId), size)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        ReminderScheduler.scheduleMidnightWidgetUpdate(context)
    }
}

class SmallVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.SMALL)
class SquareVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.SQUARE)
class BannerVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.BANNER)
class WideStripVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.WIDE_STRIP)
class MediumVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.MEDIUM)
class LargeVerseWidgetProvider : BaseVerseWidgetProvider(WidgetSize.LARGE)

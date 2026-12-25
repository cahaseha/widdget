package com.sincan.cagrinobetwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class DutyWidgetProvider : AppWidgetProvider() {

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        DutyRefreshWorker.schedulePeriodic(context)
        DutyRefreshWorker.enqueueImmediate(context)
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        DutyRefreshWorker.schedulePeriodic(context)
        for (widgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, widgetId)
        }
        DutyRefreshWorker.enqueueImmediate(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH) {
            updateAllWidgets(context, overrideText = "Güncelleniyor...")
            DutyRefreshWorker.enqueueImmediate(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.sincan.cagrinobetwidget.ACTION_REFRESH"

        fun updateAllWidgets(context: Context, overrideText: String? = null) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, DutyWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            for (id in ids) {
                updateSingleWidget(context, manager, id, overrideText)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            overrideText: String? = null
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_duty)
            val text = overrideText ?: DutyPrefs.getDisplayText(context)
            views.setTextViewText(R.id.tv_widget_status, text)

            // Widget'a dokunulduğunda anında yenile
            val refreshIntent = Intent(context, DutyWidgetProvider::class.java).apply {
                action = ACTION_REFRESH
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

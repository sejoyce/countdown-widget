package com.countdown.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.countdown.widget.data.EventDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class CountdownWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            val events = EventDatabase.getDatabase(context).eventDao().getAllEventsOnce()
            val nextEvent = events.firstOrNull { it.targetTimeMs > System.currentTimeMillis() }
                ?: events.firstOrNull()

            for (id in appWidgetIds) {
                updateWidget(context, appWidgetManager, id, nextEvent)
            }
        }
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        widgetId: Int,
        event: com.countdown.widget.data.Event?
    ) {
        val views = RemoteViews(context.packageName, R.layout.widget_countdown)

        val openApp = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widgetRoot, openApp)

        val serviceIntent = Intent(context, WidgetListService::class.java)
        views.setRemoteAdapter(R.id.widgetListView, serviceIntent)
        views.setEmptyView(R.id.widgetListView, R.id.widgetLabel)

        manager.updateAppWidget(widgetId, views)
        manager.notifyAppWidgetViewDataChanged(widgetId, R.id.widgetListView)
    }
}

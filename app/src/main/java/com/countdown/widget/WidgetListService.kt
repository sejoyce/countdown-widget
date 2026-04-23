package com.countdown.widget

import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.countdown.widget.data.EventDatabase
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class WidgetListService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent) =
        WidgetListFactory(this)
}

class WidgetListFactory(
    private val service: RemoteViewsService
) : RemoteViewsService.RemoteViewsFactory {

    private var events = listOf<com.countdown.widget.data.Event>()

    override fun onCreate() { load() }
    override fun onDataSetChanged() { load() }
    override fun onDestroy() {}

    private fun load() {
        events = runBlocking {
            EventDatabase.getDatabase(service)
                .eventDao()
                .getAllEventsOnce()
                .take(2) // show max 2
        }
    }

    override fun getCount() = events.size

    override fun getViewAt(position: Int): RemoteViews {
        val event = events[position]
        val views = RemoteViews(service.packageName, R.layout.widget_event_row)

        views.setTextViewText(R.id.rowEventName, event.name)

        val diff = event.targetTimeMs - System.currentTimeMillis()
        if (diff <= 0) {
            views.setTextViewText(R.id.rowDays, "🎉")
            views.setTextViewText(R.id.rowHours, "")
            views.setTextViewText(R.id.rowMinutes, "")
        } else {
            val d = TimeUnit.MILLISECONDS.toDays(diff)
            val h = TimeUnit.MILLISECONDS.toHours(diff) % 24
            val m = TimeUnit.MILLISECONDS.toMinutes(diff) % 60
            views.setTextViewText(R.id.rowDays, "%02d".format(abs(d)))
            views.setTextViewText(R.id.rowHours, "%02d".format(abs(h)))
            views.setTextViewText(R.id.rowMinutes, "%02d".format(abs(m)))
        }

        return views
    }

    override fun getLoadingView() = null
    override fun getViewTypeCount() = 1
    override fun getItemId(position: Int) = events[position].id.toLong()
    override fun hasStableIds() = true
}
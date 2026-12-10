package com.example.cspracticaltracker

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class ProgressWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ProgressWidget::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val prefs = context.getSharedPreferences("progress", Context.MODE_PRIVATE)
            val counts = intArrayOf(12, 12, 7, 10, 6, 10)
            var done = 0
            counts.forEachIndexed { a, n ->
                for (q in 1..n) if (prefs.getBoolean("a${a + 1}_q$q", false)) done++
            }
            val views = RemoteViews(context.packageName, R.layout.progress_widget)
            views.setTextViewText(R.id.widget_count, "$done / 57 completed")
            views.setProgressBar(R.id.widget_bar, 57, done, false)
            val intent = Intent(context, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(id, views)
        }
    }
}

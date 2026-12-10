package com.example.cspracticaltracker

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import org.json.JSONArray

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
            var total = 57
            var done = 0
            val saved = prefs.getString("editable_sets", null)
            if (saved != null) {
                try {
                    val sets = JSONArray(saved)
                    total = 0
                    for (a in 0 until sets.length()) {
                        val questions = sets.getJSONObject(a).getJSONArray("questions")
                        for (q in 0 until questions.length()) {
                            total++
                            if (prefs.getBoolean("a${a + 1}_q${q + 1}", false)) done++
                        }
                    }
                } catch (_: Exception) {
                    total = 57
                    done = 0
                    val counts = intArrayOf(12, 12, 7, 10, 6, 10)
                    counts.forEachIndexed { a, n ->
                        for (q in 1..n) if (prefs.getBoolean("a${a + 1}_q$q", false)) done++
                    }
                }
            } else {
                val counts = intArrayOf(12, 12, 7, 10, 6, 10)
                counts.forEachIndexed { a, n ->
                    for (q in 1..n) if (prefs.getBoolean("a${a + 1}_q$q", false)) done++
                }
            }
            val views = RemoteViews(context.packageName, R.layout.progress_widget)
            views.setTextViewText(R.id.widget_count, "$done / $total completed")
            views.setProgressBar(R.id.widget_bar, total.coerceAtLeast(1), done, false)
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

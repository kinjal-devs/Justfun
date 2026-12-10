package com.example.cspracticaltracker

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private val counts = intArrayOf(12, 12, 7, 10, 6, 10)
    private val prefs by lazy { getSharedPreferences("progress", MODE_PRIVATE) }
    private lateinit var summary: TextView
    private lateinit var bar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(Color.rgb(12, 20, 32))
        }
        val title = TextView(this).apply {
            text = "CS PRACTICAL TRACKER"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        summary = TextView(this).apply {
            textSize = 17f
            setTextColor(Color.rgb(110, 210, 255))
            gravity = Gravity.CENTER
            setPadding(0, 18, 0, 8)
        }
        root.addView(summary)
        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 57
        }
        root.addView(bar, LinearLayout.LayoutParams(-1, 14))
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        counts.forEachIndexed { assignment, count ->
            val heading = TextView(this).apply {
                text = "ASSIGNMENT ${assignment + 1}  •  $count QUESTIONS"
                textSize = 16f
                setTextColor(Color.WHITE)
                setPadding(0, 22, 0, 6)
            }
            list.addView(heading)
            val grid = GridLayout(this).apply { columnCount = 4 }
            for (q in 1..count) {
                val key = "a${assignment + 1}_q$q"
                val check = CheckBox(this).apply {
                    text = q.toString()
                    textSize = 15f
                    setTextColor(Color.WHITE)
                    buttonTintList = android.content.res.ColorStateList.valueOf(Color.rgb(90, 190, 255))
                    isChecked = prefs.getBoolean(key, false)
                    setOnCheckedChangeListener { _, checked ->
                        prefs.edit().putBoolean(key, checked).apply()
                        updateProgress()
                        ProgressWidget.updateAll(this@MainActivity)
                    }
                }
                grid.addView(check, GridLayout.LayoutParams().apply {
                    width = 0
                    height = -2
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                })
            }
            list.addView(grid)
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        updateProgress()
    }

    private fun updateProgress() {
        var done = 0
        counts.forEachIndexed { a, n ->
            for (q in 1..n) if (prefs.getBoolean("a${a + 1}_q$q", false)) done++
        }
        summary.text = "$done / 57 completed"
        bar.progress = done
    }
}

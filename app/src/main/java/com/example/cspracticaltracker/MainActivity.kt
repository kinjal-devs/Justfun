package com.example.cspracticaltracker

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val counts = intArrayOf(12, 12, 7, 10, 6, 10)
    private val prefs by lazy { getSharedPreferences("progress", MODE_PRIVATE) }
    private lateinit var summary: TextView
    private lateinit var bar: ProgressBar
    private val ink = Color.rgb(57, 44, 83)
    private val muted = Color.rgb(125, 111, 151)
    private val lavender = Color.rgb(145, 113, 205)
    private val page = Color.rgb(249, 246, 255)
    private val white = Color.WHITE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
            setBackgroundColor(page)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(4), 0, dp(16))
        }
        val title = TextView(this).apply {
            text = "justfun  ✿"
            textSize = 27f
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            setTextColor(ink)
        }
        val subtitle = TextView(this).apply {
            text = "A little progress, one question at a time."
            textSize = 13f
            setTextColor(muted)
            setPadding(0, dp(3), 0, 0)
        }
        top.addView(title)
        top.addView(subtitle)
        root.addView(top)

        val progressCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = rounded(lavender, 22)
        }
        val progressLabel = TextView(this).apply {
            text = "YOUR STUDY PROGRESS  ✨"
            textSize = 11f
            letterSpacing = 0.08f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        summary = TextView(this).apply {
            textSize = 25f
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            setTextColor(Color.WHITE)
            setPadding(0, dp(7), 0, dp(10))
        }
        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 57
            progressTintList = ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(190, 169, 226))
        }
        progressCard.addView(progressLabel)
        progressCard.addView(summary)
        progressCard.addView(bar, LinearLayout.LayoutParams(-1, dp(9)))
        root.addView(progressCard, LinearLayout.LayoutParams(-1, -2).apply {
            bottomMargin = dp(12)
        })

        val scroll = ScrollView(this).apply { clipToPadding = false }
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        counts.forEachIndexed { assignment, count ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(dp(15), dp(13), dp(15), dp(14))
                background = rounded(white, 18)
            }
            val heading = TextView(this).apply {
                text = "✿  Assignment " + (assignment + 1)
                textSize = 17f
                typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
                setTextColor(ink)
            }
            val detail = TextView(this).apply {
                text = count.toString() + " little questions"
                textSize = 12f
                setTextColor(muted)
                setPadding(dp(23), dp(2), 0, dp(9))
            }
            card.addView(heading)
            card.addView(detail)
            val grid = GridLayout(this).apply {
                columnCount = 3
                useDefaultMargins = false
            }
            for (q in 1..count) {
                val key = "a" + (assignment + 1) + "_q" + q
                val check = CheckBox(this).apply {
                    text = q.toString()
                    textSize = 13f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setTextColor(ink)
                    buttonTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(lavender, Color.rgb(174, 162, 195))
                    )
                    isChecked = prefs.getBoolean(key, false)
                    setPadding(dp(5), dp(5), dp(4), dp(5))
                    minHeight = dp(42)
                    setOnCheckedChangeListener { _, checked ->
                        prefs.edit().putBoolean(key, checked).apply()
                        updateProgress()
                        ProgressWidget.updateAll(this@MainActivity)
                    }
                }
                grid.addView(check, GridLayout.LayoutParams().apply {
                    width = 0
                    height = dp(44)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
            }
            card.addView(grid)
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply {
                bottomMargin = dp(11)
            })
        }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        updateProgress()
    }

    private fun updateProgress() {
        var done = 0
        counts.forEachIndexed { a, n ->
            for (q in 1..n) if (prefs.getBoolean("a" + (a + 1) + "_q" + q, false)) done++
        }
        summary.text = done.toString() + " / 57 completed"
        bar.progress = done
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

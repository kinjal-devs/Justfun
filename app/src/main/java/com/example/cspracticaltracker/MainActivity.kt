package com.example.cspracticaltracker

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.res.ColorStateList
import android.view.View
import android.widget.*
import android.app.AlertDialog
import android.text.InputType
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : Activity() {
    private val originalCounts = intArrayOf(12, 12, 7, 10, 6, 10)
    private val prefs by lazy { getSharedPreferences("progress", MODE_PRIVATE) }
    private val sets = mutableListOf<StudySet>()
    private lateinit var summary: TextView
    private lateinit var bar: ProgressBar
    private lateinit var list: LinearLayout
    private val ink = Color.rgb(57, 44, 83)
    private val muted = Color.rgb(125, 111, 151)
    private val lavender = Color.rgb(145, 113, 205)
    private val page = Color.rgb(249, 246, 255)
    private val white = Color.WHITE

    data class StudySet(var name: String, val questions: MutableList<String>)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadSets()
        window.statusBarColor = page
        window.navigationBarColor = page
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
            setBackgroundColor(page)
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(0, dp(4), 0, dp(16)) }
        top.addView(TextView(this).apply {
            text = "justfun  ✿"; textSize = 27f
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD); setTextColor(ink)
        })
        top.addView(TextView(this).apply {
            text = "A little progress, one question at a time."; textSize = 13f
            setTextColor(muted); setPadding(0, dp(3), 0, 0)
        })
        root.addView(top)

        val progressCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(18), dp(16), dp(18), dp(16))
            background = rounded(lavender, 22)
        }
        progressCard.addView(TextView(this).apply {
            text = "YOUR STUDY PROGRESS  ✨"; textSize = 11f; letterSpacing = 0.08f
            typeface = Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE)
        })
        summary = TextView(this).apply {
            textSize = 25f; typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            setTextColor(Color.WHITE); setPadding(0, dp(7), 0, dp(10))
        }
        bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            progressTintList = ColorStateList.valueOf(Color.WHITE)
            progressBackgroundTintList = ColorStateList.valueOf(Color.rgb(190, 169, 226))
        }
        progressCard.addView(summary)
        progressCard.addView(bar, LinearLayout.LayoutParams(-1, dp(9)))
        root.addView(progressCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(12) })

        val addSet = Button(this).apply {
            text = "+  Add a new set"; isAllCaps = false; textSize = 14f
            setTextColor(white); background = rounded(lavender, 16)
            setOnClickListener { askForName("New set name", "Set " + (sets.size + 1)) { name ->
                sets.add(StudySet(name, mutableListOf()))
                saveSets(); renderSets()
            } }
        }
        root.addView(addSet, LinearLayout.LayoutParams(-1, dp(48)).apply { bottomMargin = dp(10) })

        val scroll = ScrollView(this).apply { clipToPadding = false }
        list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        renderSets()
    }

    private fun loadSets() {
        val saved = prefs.getString("editable_sets", null)
        if (saved == null) {
            originalCounts.forEachIndexed { index, count ->
                sets.add(StudySet("Assignment " + (index + 1), (1..count).map { "Question $it" }.toMutableList()))
            }
            saveSets(); return
        }
        try {
            val array = JSONArray(saved)
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                val questionsJson = item.getJSONArray("questions")
                val questions = mutableListOf<String>()
                for (q in 0 until questionsJson.length()) questions.add(questionsJson.getString(q))
                sets.add(StudySet(item.getString("name"), questions))
            }
        } catch (_: Exception) {
            sets.clear()
            originalCounts.forEachIndexed { index, count ->
                sets.add(StudySet("Assignment " + (index + 1), (1..count).map { "Question $it" }.toMutableList()))
            }
            saveSets()
        }
    }

    private fun saveSets() {
        val array = JSONArray()
        sets.forEach { set ->
            val item = JSONObject(); item.put("name", set.name)
            val questions = JSONArray()
            set.questions.forEach { questions.put(it) }
            item.put("questions", questions); array.put(item)
        }
        prefs.edit().putString("editable_sets", array.toString()).apply()
    }

    private fun renderSets() {
        list.removeAllViews()
        sets.forEachIndexed { setIndex, studySet ->
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; setPadding(dp(15), dp(13), dp(15), dp(14))
                background = rounded(white, 18)
            }
            card.addView(TextView(this).apply {
                text = "✿  " + studySet.name; textSize = 17f
                typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD); setTextColor(ink)
            })
            card.addView(TextView(this).apply {
                text = studySet.questions.size.toString() + " little questions"; textSize = 12f
                setTextColor(muted); setPadding(dp(23), dp(2), 0, dp(9))
            })
            val grid = GridLayout(this).apply { columnCount = 2; useDefaultMargins = false }
            studySet.questions.forEachIndexed { questionIndex, question ->
                val key = "a" + (setIndex + 1) + "_q" + (questionIndex + 1)
                val check = CheckBox(this).apply {
                    text = question; textSize = 13f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL); setTextColor(ink)
                    buttonTintList = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(lavender, Color.rgb(174, 162, 195))
                    )
                    isChecked = prefs.getBoolean(key, false)
                    setPadding(dp(5), dp(5), dp(4), dp(5)); minHeight = dp(44)
                    setOnCheckedChangeListener { _, checked ->
                        prefs.edit().putBoolean(key, checked).apply()
                        updateProgress(); ProgressWidget.updateAll(this@MainActivity)
                    }
                }
                grid.addView(check, GridLayout.LayoutParams().apply {
                    width = 0; height = dp(48)
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(2), dp(2), dp(2), dp(2))
                })
            }
            card.addView(grid)
            card.addView(Button(this).apply {
                text = "+ Add question"; isAllCaps = false; textSize = 12f
                setTextColor(lavender); background = rounded(Color.rgb(245, 240, 253), 12)
                setOnClickListener {
                    askForName("New question", "Question " + (studySet.questions.size + 1)) { name ->
                        studySet.questions.add(name); saveSets(); renderSets()
                        updateProgress(); ProgressWidget.updateAll(this@MainActivity)
                    }
                }
            }, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(8) })
            list.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(11) })
        }
        updateProgress()
    }

    private fun askForName(title: String, hint: String, onSave: (String) -> Unit) {
        val field = EditText(this).apply {
            setSingleLine(true)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
            setText(hint); selectAll(); setPadding(dp(12), dp(10), dp(12), dp(10))
        }
        AlertDialog.Builder(this).setTitle(title).setView(field)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Add") { _, _ ->
                val value = field.text.toString().trim()
                if (value.isNotEmpty()) onSave(value)
            }.show()
    }

    private fun updateProgress() {
        var total = 0; var done = 0
        sets.forEachIndexed { setIndex, studySet ->
            studySet.questions.forEachIndexed { questionIndex, _ ->
                total++
                if (prefs.getBoolean("a" + (setIndex + 1) + "_q" + (questionIndex + 1), false)) done++
            }
        }
        summary.text = "$done / $total completed"
        bar.max = total.coerceAtLeast(1); bar.progress = done
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = dp(radius).toFloat() }
    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}

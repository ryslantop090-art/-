package com.lessons.widget

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Calendar

class MainActivity : Activity() {
    private var sel = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun c(s: String) = Color.parseColor(s)

    /** «Жидкое стекло»: полупрозрачная заливка + тонкая светлая обводка. */
    private fun glass(r: Int, fill: String = "#1FFFFFFF", stroke: String = "#33FFFFFF") = GradientDrawable().apply {
        setColor(c(fill)); cornerRadius = dp(r).toFloat(); setStroke(dp(1), c(stroke))
    }

    private fun tv(text: String, size: Float, color: Int, bold: Boolean = false) = TextView(this).apply {
        this.text = text; textSize = size; setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
    }

    override fun onResume() { super.onResume(); render() }

    private fun render() {
        window.statusBarColor = Color.TRANSPARENT
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(20), dp(44), dp(20), dp(32)) }
        setContentView(ScrollView(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR, intArrayOf(c("#0B0D26"), c("#221A55"), c("#0E2A4A"))
            )
            addView(col)
        })

        val today = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val full = mapOf(1 to "Воскресенье", 2 to "Понедельник", 3 to "Вторник", 4 to "Среда", 5 to "Четверг", 6 to "Пятница", 7 to "Суббота")
        val short = mapOf(2 to "Пн", 3 to "Вт", 4 to "Ср", 5 to "Чт", 6 to "Пт", 7 to "Сб")

        col.addView(tv(Schedule.CLASS_NAME.uppercase(), 12f, c("#B9C4FF"), true).apply { letterSpacing = 0.1f })
        col.addView(tv(full[sel] ?: "", 30f, Color.WHITE, true))
        if (sel == today) col.addView(tv("сегодня", 14f, c("#A9B0DC")))

        // выбор дня
        val chips = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, dp(16), 0, dp(4)) }
        for (d in 2..7) {
            if (d == 7 && Schedule.days[d].isNullOrEmpty()) continue
            chips.addView(tv(short[d]!!, 14f, Color.WHITE, d == sel).apply {
                setPadding(dp(15), dp(9), dp(15), dp(9))
                background = if (d == sel) glass(18, "#4DFFFFFF", "#80FFFFFF") else glass(18)
                alpha = if (d == sel) 1f else 0.75f
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginEnd = dp(8) }
                setOnClickListener { sel = d; render() }
            })
        }
        col.addView(chips)

        // напоминалка
        col.addView(tv("🔔   Установить напоминалку", 15f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER; setPadding(dp(16), dp(15), dp(16), dp(15))
            background = glass(20, "#40A68BFF", "#80C9B8FF")
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(14) }
            setOnClickListener { startActivity(Intent(this@MainActivity, ReminderActivity::class.java)) }
        })

        val rem = Reminders.all(this)
        if (rem.isNotEmpty()) {
            col.addView(tv("НАПОМИНАНИЯ · нажми, чтобы удалить", 11f, c("#8E94C4"), true).apply { setPadding(0, dp(20), 0, dp(2)) })
            rem.forEach { r ->
                col.addView(tv("${Reminders.whenText(r.at)}  ·  ${r.text}", 14f, Color.WHITE).apply {
                    setPadding(dp(16), dp(11), dp(16), dp(11)); background = glass(16)
                    layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) }
                    setOnClickListener { Reminders.remove(this@MainActivity, r.id); render() }
                })
            }
        }

        col.addView(tv("УРОКИ", 11f, c("#8E94C4"), true).apply { setPadding(0, dp(20), 0, 0) })
        val nowMin = Calendar.getInstance().let { it.get(Calendar.HOUR_OF_DAY) * 60 + it.get(Calendar.MINUTE) }
        val slots = LessonLogic.slotsFor(sel)
        if (slots.isEmpty()) col.addView(tv("В этот день уроков нет", 16f, c("#A9B0DC")).apply { setPadding(0, dp(12), 0, 0) })

        slots.forEach { s ->
            val isToday = sel == today
            val active = isToday && nowMin >= s.start && nowMin < s.end
            val done = isToday && nowMin >= s.end
            val st = SubjectStyle.of(s.lesson.subject)

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(12), dp(14), dp(12))
                background = if (active) glass(24, "#33FFFFFF", "#B3FFFFFF") else glass(24)
                alpha = if (done) 0.45f else 1f
                layoutParams = LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) }
            }
            card.addView(TextView(this).apply {
                text = st.emoji; textSize = 22f; gravity = Gravity.CENTER
                background = GradientDrawable().apply {
                    setColor((st.color and 0x00FFFFFF) or 0x59000000); cornerRadius = dp(16).toFloat()
                    setStroke(dp(1), c("#40FFFFFF"))
                }
                layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            })
            val mid = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { marginStart = dp(12) }
            }
            mid.addView(tv(s.lesson.subject, 16f, Color.WHITE, true))
            val lessonNo = s.lesson.num?.let { "$it урок · " } ?: "внеурочное · "
            mid.addView(tv("$lessonNo${LessonLogic.hm(s.start)}–${LessonLogic.hm(s.end)}", 12.5f, c("#A9B0DC")))
            card.addView(mid)
            if (s.lesson.room.isNotEmpty()) card.addView(tv(s.lesson.room, 12f, Color.WHITE, true).apply {
                setPadding(dp(10), dp(5), dp(10), dp(5)); background = glass(12, "#26FFFFFF", "#4DFFFFFF")
            })
            col.addView(card)
        }
        col.addView(tv("Виджет: долгое нажатие на рабочем столе → Виджеты → Уроки", 12f, c("#8E94C4")).apply { setPadding(0, dp(26), 0, 0) })
    }
}

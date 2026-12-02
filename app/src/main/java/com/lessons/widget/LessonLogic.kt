package com.lessons.widget

import java.util.Calendar

data class Slot(val lesson: Lesson, val start: Int, val end: Int) // минуты от полуночи

/** Строка в правой панели «ДАЛЬШЕ». */
data class NextItem(val emoji: String, val title: String, val sub: String)

data class WidgetState(
    val label: String, val title: String, val room: String, val time: String,
    val timerMs: Long,          // >=0 — показать живой таймер, -1 — не показывать
    val timerLabel: String, val progress: Int,
    val emoji: String, val tint: Int,
    val panelTitle: String, val panelCount: String, val next: List<NextItem>
)

object LessonLogic {
    private fun min(s: String) = s.split(":").let { it[0].toInt() * 60 + it[1].toInt() }
    fun hm(m: Int) = "%d:%02d".format(m / 60, m % 60)

    fun slotsFor(dow: Int): List<Slot> =
        Schedule.days[dow].orEmpty().map { Slot(it, min(it.start), min(it.end)) }.sortedBy { it.start }

    private fun item(s: Slot): NextItem {
        val st = SubjectStyle.of(s.lesson.subject)
        val sub = hm(s.start) + if (s.lesson.room.isEmpty()) "" else " · " + s.lesson.room.removePrefix("каб. ")
        return NextItem(st.emoji, SubjectStyle.short(s.lesson.subject), sub)
    }

    private fun panel(list: List<Slot>, title: String = "ДАЛЬШЕ"): Triple<String, String, List<NextItem>> =
        Triple(title, if (list.isEmpty()) "" else "ещё ${list.size}", list.take(3).map { item(it) })

    private val WHEN = mapOf(
        Calendar.MONDAY to "В понедельник", Calendar.TUESDAY to "Во вторник", Calendar.WEDNESDAY to "В среду",
        Calendar.THURSDAY to "В четверг", Calendar.FRIDAY to "В пятницу", Calendar.SATURDAY to "В субботу",
        Calendar.SUNDAY to "В воскресенье"
    )

    fun state(now: Calendar = Calendar.getInstance()): WidgetState {
        val nowMs = ((now.get(Calendar.HOUR_OF_DAY) * 60L + now.get(Calendar.MINUTE)) * 60 +
                now.get(Calendar.SECOND)) * 1000 + now.get(Calendar.MILLISECOND)
        val slots = slotsFor(now.get(Calendar.DAY_OF_WEEK))
        val cur = slots.firstOrNull { nowMs >= it.start * 60_000L && nowMs < it.end * 60_000L }
        val upcoming = slots.filter { it.start * 60_000L > nowMs }

        // Идёт урок
        if (cur != null) {
            val total = (cur.end - cur.start) * 60_000L
            val p = ((nowMs - cur.start * 60_000L) * 100 / total).toInt().coerceIn(1, 100)
            val st = SubjectStyle.of(cur.lesson.subject)
            val (pt, pc, items) = panel(upcoming)
            return WidgetState(
                label = cur.lesson.num?.let { "СЕЙЧАС · $it УРОК" } ?: "СЕЙЧАС · ВНЕУРОЧНОЕ",
                title = SubjectStyle.short(cur.lesson.subject), room = cur.lesson.room,
                time = "${hm(cur.start)}–${hm(cur.end)}",
                timerMs = cur.end * 60_000L - nowMs, timerLabel = "до конца", progress = p,
                emoji = st.emoji, tint = st.color, panelTitle = pt, panelCount = pc, next = items
            )
        }
        // Перемена или утро до первого урока
        val first = upcoming.firstOrNull()
        if (first != null) {
            val st = SubjectStyle.of(first.lesson.subject)
            val (pt, pc, items) = panel(upcoming.drop(1))
            return WidgetState(
                label = if (nowMs < slots.first().start * 60_000L) "СЛЕДУЮЩИЙ УРОК" else "ПЕРЕМЕНА · ДАЛЬШЕ",
                title = SubjectStyle.short(first.lesson.subject), room = first.lesson.room,
                time = "Сегодня · ${hm(first.start)}–${hm(first.end)}",
                timerMs = first.start * 60_000L - nowMs, timerLabel = "до начала", progress = 0,
                emoji = st.emoji, tint = st.color, panelTitle = pt, panelCount = pc, next = items
            )
        }
        // На сегодня всё — показываем ближайший учебный день
        val c = now.clone() as Calendar
        for (i in 1..7) {
            c.add(Calendar.DAY_OF_YEAR, 1)
            val dow = c.get(Calendar.DAY_OF_WEEK)
            val ds = slotsFor(dow)
            val f = ds.firstOrNull() ?: continue
            val st = SubjectStyle.of(f.lesson.subject)
            val (pt, pc, items) = panel(ds.drop(1))
            val day = if (i == 1) "Завтра" else WHEN[dow] ?: ""
            return WidgetState(
                label = "СЛЕДУЮЩИЙ УРОК", title = SubjectStyle.short(f.lesson.subject), room = f.lesson.room,
                time = "$day · ${hm(f.start)}–${hm(f.end)}",
                timerMs = -1, timerLabel = "Уроки закончились 🎉", progress = 0,
                emoji = st.emoji, tint = st.color, panelTitle = pt, panelCount = pc, next = items
            )
        }
        return WidgetState(
            "РАСПИСАНИЕ", "Уроков нет", "", "", -1, "Отдыхай 🎉", 0, "🌙", 0xFF7B6CFF.toInt(),
            "ДАЛЬШЕ", "", emptyList()
        )
    }

    /** Когда перерисовать виджет в следующий раз: начало/конец урока (или раз в 2 мин для полоски прогресса). */
    fun nextRefreshMillis(now: Calendar = Calendar.getInstance()): Long {
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val slots = slotsFor(now.get(Calendar.DAY_OF_WEEK))
        val edge = slots.flatMap { listOf(it.start, it.end) }.filter { it > nowMin }.minOrNull()
        val t = now.clone() as Calendar
        t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0)
        if (edge != null) { t.set(Calendar.HOUR_OF_DAY, edge / 60); t.set(Calendar.MINUTE, edge % 60) }
        else { t.add(Calendar.DAY_OF_YEAR, 1); t.set(Calendar.HOUR_OF_DAY, 0); t.set(Calendar.MINUTE, 1) }
        val inLesson = slots.any { nowMin >= it.start && nowMin < it.end }
        return if (inLesson) minOf(t.timeInMillis, now.timeInMillis + 120_000) else t.timeInMillis
    }
}

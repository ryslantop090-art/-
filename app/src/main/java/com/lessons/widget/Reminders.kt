package com.lessons.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar
import kotlin.random.Random

object Reminders {
    data class Item(val id: Int, val at: Long, val text: String)

    private fun prefs(c: Context) = c.getSharedPreferences("reminders", Context.MODE_PRIVATE)

    fun all(c: Context): List<Item> =
        prefs(c).getStringSet("items", emptySet())!!.mapNotNull { s ->
            val p = s.split("\t", limit = 3)
            val id = p.getOrNull(0)?.toIntOrNull()
            val at = p.getOrNull(1)?.toLongOrNull()
            if (id == null || at == null || p.size < 3) null else Item(id, at, p[2])
        }.sortedBy { it.at }

    private fun save(c: Context, list: List<Item>) =
        prefs(c).edit().putStringSet("items", list.map { "${it.id}\t${it.at}\t${it.text}" }.toSet()).apply()

    fun add(c: Context, at: Long, text: String): Item {
        val clean = text.replace(Regex("[\\t\\r\\n]"), " ").trim().ifEmpty { "Напоминание" }
        val item = Item(Random.nextInt(1, Int.MAX_VALUE), at, clean)
        save(c, all(c) + item)
        schedule(c, item)
        return item
    }

    fun remove(c: Context, id: Int) {
        val list = all(c)
        list.firstOrNull { it.id == id }?.let { cancel(c, it) }
        save(c, list.filter { it.id != id })
    }

    private fun pi(c: Context, item: Item) = PendingIntent.getBroadcast(
        c, item.id,
        Intent(c, ReminderReceiver::class.java).putExtra("id", item.id).putExtra("text", item.text),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun schedule(c: Context, item: Item) {
        val am = c.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val show = PendingIntent.getActivity(
            c, 0, Intent(c, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        // setAlarmClock — точное время и не требует спец. разрешений
        am.setAlarmClock(AlarmManager.AlarmClockInfo(item.at, show), pi(c, item))
    }

    fun cancel(c: Context, item: Item) =
        (c.getSystemService(Context.ALARM_SERVICE) as AlarmManager).cancel(pi(c, item))

    fun whenText(at: Long): String {
        val now = Calendar.getInstance()
        val t = Calendar.getInstance().apply { timeInMillis = at }
        val hm = "%02d:%02d".format(t.get(Calendar.HOUR_OF_DAY), t.get(Calendar.MINUTE))
        val d = t.get(Calendar.DAY_OF_YEAR) - now.get(Calendar.DAY_OF_YEAR)
        return when {
            t.get(Calendar.YEAR) == now.get(Calendar.YEAR) && d == 0 -> "Сегодня $hm"
            t.get(Calendar.YEAR) == now.get(Calendar.YEAR) && d == 1 -> "Завтра $hm"
            else -> "%02d.%02d %s".format(t.get(Calendar.DAY_OF_MONTH), t.get(Calendar.MONTH) + 1, hm)
        }
    }
}

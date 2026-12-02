package com.lessons.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import android.view.View
import android.widget.RemoteViews

class NextLessonWidget : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        ids.forEach { mgr.updateAppWidget(it, build(ctx)) }
        scheduleNext(ctx)
    }

    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        if (intent.action == TICK) {
            val mgr = AppWidgetManager.getInstance(ctx)
            onUpdate(ctx, mgr, mgr.getAppWidgetIds(ComponentName(ctx, NextLessonWidget::class.java)))
        }
    }

    private fun scheduleNext(ctx: Context) {
        val pi = PendingIntent.getBroadcast(
            ctx, 0, Intent(ctx, NextLessonWidget::class.java).setAction(TICK),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val t = LessonLogic.nextRefreshMillis()
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())
            am.setExactAndAllowWhileIdle(AlarmManager.RTC, t, pi)
        else
            am.setAndAllowWhileIdle(AlarmManager.RTC, t, pi)
    }

    private fun build(ctx: Context): RemoteViews {
        val s = LessonLogic.state()
        val v = RemoteViews(ctx.packageName, R.layout.widget_next_lesson)

        // Фон под цвет предмета
        v.setInt(R.id.bgBase, "setColorFilter", SubjectStyle.deep(s.tint))
        v.setInt(R.id.iconBg, "setColorFilter", (s.tint and 0x00FFFFFF) or 0x66000000)

        // Левая часть
        v.setTextViewText(R.id.label, s.label)
        v.setTextViewText(R.id.emoji, s.emoji)
        v.setTextViewText(R.id.title, s.title)
        v.setTextViewText(R.id.time, s.time)
        v.setTextViewText(R.id.room, s.room)
        v.setViewVisibility(R.id.room, if (s.room.isEmpty()) View.GONE else View.VISIBLE)
        v.setTextViewText(R.id.timerLabel, s.timerLabel)
        if (s.timerMs >= 0) {
            // Живой обратный отсчёт по секундам — рисует сама система, без перерисовок виджета
            v.setViewVisibility(R.id.timer, View.VISIBLE)
            v.setChronometerCountDown(R.id.timer, true)
            v.setChronometer(R.id.timer, SystemClock.elapsedRealtime() + s.timerMs, null, true)
        } else {
            v.setViewVisibility(R.id.timer, View.GONE)
        }
        v.setProgressBar(R.id.progress, 100, s.progress, false)
        v.setViewVisibility(R.id.progress, if (s.progress > 0) View.VISIBLE else View.INVISIBLE)

        // Правая панель «ДАЛЬШЕ»
        v.setTextViewText(R.id.panelTitle, s.panelTitle)
        v.setTextViewText(R.id.panelCount, s.panelCount)
        val rows = listOf(
            Triple(R.id.r1, R.id.e1, Pair(R.id.t1, R.id.s1)),
            Triple(R.id.r2, R.id.e2, Pair(R.id.t2, R.id.s2)),
            Triple(R.id.r3, R.id.e3, Pair(R.id.t3, R.id.s3)),
        )
        // Если дальше уроков нет, но день ещё идёт — одна строка «последний урок»
        val items = if (s.next.isEmpty() && s.timerMs >= 0)
            listOf(NextItem("🎉", "Последний урок", "на сегодня")) else s.next
        rows.forEachIndexed { i, (row, em, ts) ->
            val item = items.getOrNull(i)
            if (item == null) {
                v.setViewVisibility(row, View.GONE)
            } else {
                v.setViewVisibility(row, View.VISIBLE)
                v.setTextViewText(em, item.emoji)
                v.setTextViewText(ts.first, item.title)
                v.setTextViewText(ts.second, item.sub)
            }
        }

        val fl = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        v.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(ctx, 1, Intent(ctx, MainActivity::class.java), fl))
        v.setOnClickPendingIntent(R.id.bell, PendingIntent.getActivity(ctx, 2, Intent(ctx, ReminderActivity::class.java), fl))
        return v
    }

    companion object { const val TICK = "com.lessons.widget.TICK" }
}

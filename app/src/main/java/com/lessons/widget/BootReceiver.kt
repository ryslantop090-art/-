package com.lessons.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** После перезагрузки телефона возвращаем будильники напоминаний и обновляем виджет. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val now = System.currentTimeMillis()
        Reminders.all(ctx).forEach { if (it.at > now) Reminders.schedule(ctx, it) else Reminders.remove(ctx, it.id) }
        ctx.sendBroadcast(Intent(ctx, NextLessonWidget::class.java).setAction(NextLessonWidget.TICK))
    }
}

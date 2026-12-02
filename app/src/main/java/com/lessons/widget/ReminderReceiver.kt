package com.lessons.widget

import android.app.*
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale

/** Срабатывает в назначенное время: вибрация + уведомление + голос читает текст напоминания. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val text = intent.getStringExtra("text") ?: return
        val id = intent.getIntExtra("id", 0)
        Reminders.remove(ctx, id)
        notify(ctx, id, text)
        vibrate(ctx)
        speak(ctx, text, goAsync())
    }

    private fun notify(ctx: Context, id: Int, text: String) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel("reminders", "Напоминания", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null); enableVibration(false)
            }
        )
        val open = PendingIntent.getActivity(
            ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE
        )
        nm.notify(id, Notification.Builder(ctx, "reminders")
            .setSmallIcon(R.drawable.ic_book)
            .setContentTitle("Напоминание")
            .setContentText(text)
            .setStyle(Notification.BigTextStyle().bigText(text))
            .setCategory(Notification.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build())
    }

    @Suppress("DEPRECATION")
    private fun vibrate(ctx: Context) {
        val v = ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        v.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 500, 250, 500, 250, 800), -1))
    }

    private fun speak(ctx: Context, text: String, pending: BroadcastReceiver.PendingResult) {
        var finished = false
        var tts: TextToSpeech? = null
        fun finish() {
            if (finished) return
            finished = true
            tts?.shutdown()
            pending.finish()
        }
        Handler(Looper.getMainLooper()).postDelayed({ finish() }, 9000)
        tts = TextToSpeech(ctx.applicationContext) { status ->
            val t = tts
            if (status != TextToSpeech.SUCCESS || t == null) { finish(); return@TextToSpeech }
            t.language = Locale("ru")
            t.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build()
            )
            t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) { finish() }
                @Deprecated("Deprecated in Java") override fun onError(id: String?) { finish() }
            })
            t.speak("Напоминание. $text", TextToSpeech.QUEUE_FLUSH, null, "reminder")
        }
    }
}

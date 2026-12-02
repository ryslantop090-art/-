package com.lessons.widget

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TimePicker
import android.widget.Toast
import java.util.Calendar

/** Окошко «Установить напоминалку»: текст + время. */
class ReminderActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reminder)
        val text = findViewById<EditText>(R.id.text)
        val picker = findViewById<TimePicker>(R.id.picker)
        picker.setIs24HourView(true)
        val c = Calendar.getInstance().apply { add(Calendar.MINUTE, 10) }
        picker.hour = c.get(Calendar.HOUR_OF_DAY)
        picker.minute = c.get(Calendar.MINUTE)

        findViewById<Button>(R.id.cancel).setOnClickListener { finish() }
        findViewById<Button>(R.id.save).setOnClickListener {
            val at = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, picker.hour); set(Calendar.MINUTE, picker.minute)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            Reminders.add(this, at, text.text.toString())
            Toast.makeText(this, "Напомню: ${Reminders.whenText(at)}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}

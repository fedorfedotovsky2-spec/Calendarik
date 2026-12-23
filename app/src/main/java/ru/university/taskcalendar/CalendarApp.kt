package ru.university.taskcalendar

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.appcompat.app.AppCompatDelegate

class CalendarApp : Application() {
    override fun onCreate() {
        super.onCreate()
        applyTheme(getSharedPreferences("calendar", MODE_PRIVATE).getBoolean("dark", false))
        val channel = NotificationChannel(
            REMINDER_CHANNEL,
            getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = getString(R.string.reminder_channel_description)
        getSystemService(NotificationManager::class.java)!!.createNotificationChannel(channel)
    }

    companion object {
        fun applyTheme(dark: Boolean) {
            AppCompatDelegate.setDefaultNightMode(
                if (dark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        const val REMINDER_CHANNEL = "calendar_due"
    }
}

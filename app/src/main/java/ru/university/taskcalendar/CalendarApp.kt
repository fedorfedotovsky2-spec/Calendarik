package ru.university.taskcalendar

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager

class CalendarApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val channel = NotificationChannel(
            REMINDER_CHANNEL,
            getString(R.string.reminder_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        )
        channel.description = getString(R.string.reminder_channel_description)
        getSystemService(NotificationManager::class.java)!!.createNotificationChannel(channel)
    }

    companion object {
        const val REMINDER_CHANNEL = "calendar_due"
    }
}

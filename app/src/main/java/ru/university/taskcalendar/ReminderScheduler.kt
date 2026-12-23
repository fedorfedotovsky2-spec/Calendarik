package ru.university.taskcalendar

import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeParseException

internal fun Task.deadlineMillis(zone: ZoneId = ZoneId.systemDefault()): Long? {
    if (isDone || time.isBlank()) return null
    return try {
        LocalDateTime.parse("${date}T$time").atZone(zone).toInstant().toEpochMilli()
    } catch (_: DateTimeParseException) {
        null
    }
}

class ReminderScheduler(context: Context) {
    private val app = context.applicationContext
    private val alarms = app.getSystemService(AlarmManager::class.java)!!
    private val notices = app.getSystemService(NotificationManager::class.java)!!

    // Номер запроса совпадает с ключом Room. Два дела на одну минуту независимы.
    private fun event(id: Int) = Intent(app, ReminderReceiver::class.java).putExtra(TASK_ID, id)

    private fun removeAlarm(id: Int) {
        val existing = PendingIntent.getBroadcast(
            app, id, event(id), PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (existing != null) {
            alarms.cancel(existing)
            existing.cancel()
        }
    }

    fun cancel(id: Int) {
        removeAlarm(id)
        notices.cancel(id)
    }

    fun sync(task: Task) {
        notices.cancel(task.id)
        restore(task)
    }

    // Перестройка расписания при смене часового пояса сохраняет уведомления в шторке.
    internal fun restore(task: Task) {
        removeAlarm(task.id)
        val due = task.deadlineMillis() ?: return
        if (due <= System.currentTimeMillis()) return
        val signal = PendingIntent.getBroadcast(
            app, task.id, event(task.id).putExtra(DUE, due), PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()) {
            try {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, signal)
                return
            } catch (_: SecurityException) {
                // На некоторых устройствах доступ может быть отозван после проверки.
            }
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, due, signal)
    }

    companion object {
        const val TASK_ID = "task_id"
        const val DUE = "due_millis"
    }
}

package ru.university.taskcalendar

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.TaskStackBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderScheduler.TASK_ID, -1)
        val due = intent.getLongExtra(ReminderScheduler.DUE, -1L)
        if (id <= 0 || due <= 0L) return
        readTasks(context) { repository ->
            // Пока сигнал шёл, запись могли удалить, выполнить или перенести.
            val task = repository.find(id) ?: return@readTasks
            if (task.deadlineMillis() == due) show(context, task)
        }
    }

    private fun show(context: Context, task: Task) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val notices = context.getSystemService(NotificationManager::class.java)!!
        if (!notices.areNotificationsEnabled()) return

        val details = Intent(context, TaskDetailsActivity::class.java)
            .putExtra(ReminderScheduler.TASK_ID, task.id)
        val open = TaskStackBuilder.create(context)
            .addNextIntent(Intent(context, MainActivity::class.java).putExtra("date", task.date))
            .addNextIntent(details)
            .getPendingIntent(task.id, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val text = if (task.description.isBlank()) {
            context.getString(R.string.reminder_at, task.time)
        } else {
            context.getString(R.string.reminder_with_note, task.time, task.description)
        }
        val notice = NotificationCompat.Builder(context, CalendarApp.REMINDER_CHANNEL)
            .setSmallIcon(R.drawable.ic_task_due)
            .setContentTitle(task.title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        notices.notify(task.id, notice)
    }
}

class RestoreRemindersReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
            android.app.AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED -> Unit
            else -> return
        }
        readTasks(context) { repository ->
            val scheduler = ReminderScheduler(context)
            repository.allOnce().forEach { task ->
                if (task.deadlineMillis() != null) scheduler.restore(task)
            }
        }
    }
}

// Система удерживает процесс до finish(), пока корутина запрашивает Room.
private fun BroadcastReceiver.readTasks(context: Context, work: suspend (TaskRepository) -> Unit) {
    val result = goAsync()
    CoroutineScope(Dispatchers.IO).launch {
        try {
            work(TaskRepository(context.applicationContext))
        } catch (error: Exception) {
            Log.e("CalendarReminder", "Не удалось обработать напоминание", error)
        } finally {
            result.finish()
        }
    }
}

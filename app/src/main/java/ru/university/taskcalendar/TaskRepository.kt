package ru.university.taskcalendar

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import java.time.LocalDate

class TaskRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val dao = db.taskDao()

    fun forDay(date: String) = dao.getTasksByDate(date)
    fun marks(month: String) = dao.getDatesWithTasks("$month-%")
    fun task(id: Int) = dao.observe(id)
    private val reminders = ReminderScheduler(context)
    suspend fun find(id: Int) = dao.getTaskById(id)
    suspend fun allOnce() = dao.getAllOnce()

    suspend fun add(task: Task) {
        val id = dao.insert(task).toInt()
        reminders.sync(task.copy(id = id))
    }

    suspend fun update(task: Task) {
        dao.update(task)
        reminders.sync(task)
    }

    suspend fun delete(task: Task) {
        dao.delete(task)
        reminders.cancel(task.id)
    }

    suspend fun setDone(id: Int, done: Boolean) {
        dao.setDone(id, done)
        find(id)?.let(reminders::sync)
    }

    // Долгое нажатие на «+» в отладочной сборке. Повторный запуск не добавляет копий.
    suspend fun insertExamples() {
        if (!BuildConfig.DEBUG) return
        val today = LocalDate.now().toString()
        val rows = db.withTransaction {
            if (dao.getAllOnce().isEmpty()) {
                dao.insert(Task(title = "Собрать макет", date = today))
                dao.insert(Task(title = "Обсудить проект", date = today))
            }
            dao.getAllOnce()
        }
        Log.d("DB_TEST", "Room · tasks = ${rows.size}")
        rows.forEach { Log.d("DB_TEST", "id=${it.id}, date=${it.date}, done=${it.isDone}") }
    }
}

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
    suspend fun add(task: Task) { dao.insert(task) }
    suspend fun update(task: Task) { dao.update(task) }
    suspend fun delete(task: Task) { dao.delete(task) }
    suspend fun setDone(id: Int, done: Boolean) { dao.setDone(id, done) }

    // Долгое нажатие на «+» в отладочной сборке. Повторный запуск не добавляет копий.
    suspend fun insertExamples() {
        if (!BuildConfig.DEBUG) return
        val today = LocalDate.now().toString()
        val rows = db.withTransaction {
            if (dao.getAllOnce().isEmpty()) {
                dao.insert(Task(title = "Собрать макет", date = today))
                dao.insert(Task(title = "Обсудить проект", date = today, time = "18:30"))
            }
            dao.getAllOnce()
        }
        Log.d("DB_TEST", "Room · tasks = ${rows.size}")
        rows.forEach { Log.d("DB_TEST", "id=${it.id}, date=${it.date}, done=${it.isDone}") }
    }
}

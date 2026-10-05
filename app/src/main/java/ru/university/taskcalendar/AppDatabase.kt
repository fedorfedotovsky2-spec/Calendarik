package ru.university.taskcalendar

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Объединяет все таблицы (entities) и все DAO в одну базу данных.
 * version — номер версии схемы (увеличивают, когда меняют структуру таблиц).
 */
@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {
        // Единственный экземпляр базы на всё приложение (синглтон)
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "task_calendar.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
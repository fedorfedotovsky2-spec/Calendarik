package ru.university.taskcalendar

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Одна задача = одна строка в таблице "tasks".
 * Поля класса = столбцы таблицы.
 */
@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String = "",
    val date: String,          // "2026-10-06" — формат yyyy-MM-dd
    val time: String = "",     // "14:30" — формат HH:mm
    val isDone: Boolean = false
)
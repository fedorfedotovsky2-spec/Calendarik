package ru.university.taskcalendar

/**
 * Одна задача.
 * date хранится строкой "2026-10-06", time — строкой "14:30".
 */
data class Task(
    val id: Int = 0,
    val title: String,
    val description: String = "",
    val date: String,
    val time: String = "",
    val isDone: Boolean = false
)
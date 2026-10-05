package ru.university.taskcalendar

/** Как сортировать список задач. */
enum class SortMode {
    BY_DATE,        // по дате и времени
    BY_TITLE,       // по алфавиту
    UNDONE_FIRST    // сначала невыполненные
}
package ru.university.taskcalendar

import java.text.Collator
import java.util.Locale

/** Как сортировать список задач. */
enum class SortMode {
    BY_DATE,        // по дате и времени
    BY_TITLE,       // по алфавиту
    UNDONE_FIRST    // сначала невыполненные
}

internal fun visibleTasks(tasks: List<Task>, query: String, order: SortMode): List<Task> {
    val term = query.trim()
    val found = tasks.filter { it.title.contains(term, ignoreCase = true) }
    val chronology = compareBy<Task>({ it.date }, { it.time }, { it.id })
    return when (order) {
        SortMode.BY_DATE -> found.sortedWith(chronology)
        SortMode.UNDONE_FIRST -> found.sortedWith(compareBy<Task> { it.isDone }.then(chronology))
        SortMode.BY_TITLE -> {
            val letters = Collator.getInstance(Locale.forLanguageTag("ru")).apply { strength = Collator.SECONDARY }
            val alphabet = Comparator<Task> { left, right -> letters.compare(left.title, right.title) }
            found.sortedWith(alphabet.then(chronology))
        }
    }
}

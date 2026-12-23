package ru.university.taskcalendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class CalendarLogicTest {
    private val due = Task(9, "Показать макет", date = "2028-02-29", time = "10:15")
    private val morning = due.copy(id = 7, time = "08:40", title = "Забрать макет", isDone = true)
    private val anyTime = due.copy(id = 11, time = "", title = "Альбом")
    private val rows = listOf(due, morning, anyTime)

    @Test fun orderWithinDay() {
        assertEquals(listOf(anyTime, morning, due), visibleTasks(rows, "", SortMode.BY_DATE))
        assertEquals(listOf(anyTime, morning, due), visibleTasks(rows, "", SortMode.BY_TITLE))
        assertEquals(listOf(anyTime, due, morning), visibleTasks(rows, "", SortMode.UNDONE_FIRST))
    }

    @Test fun filterByCyrillicTitle() {
        assertEquals(listOf(due, morning), visibleTasks(rows, "  МаКЕТ ", SortMode.UNDONE_FIRST))
        assertEquals(emptyList<Task>(), visibleTasks(rows, "письмо", SortMode.BY_TITLE))
    }

    @Test fun alphabeticalOrderIndependentOfTime() {
        val early = due.copy(title = "Яблоко", time = "07:00")
        assertEquals(listOf(morning, early), visibleTasks(listOf(early, morning), "", SortMode.BY_TITLE))
    }

    @Test fun deadlineInLocalZone() {
        assertEquals(Instant.parse("2028-02-29T07:15:00Z").toEpochMilli(),
            due.deadlineMillis(ZoneId.of("Europe/Moscow")))
    }

    @Test fun ignoreCompletedUntimedOrInvalidDates() {
        assertNull(morning.deadlineMillis())
        assertNull(anyTime.deadlineMillis())
        assertNull(due.copy(date = "2027-02-29").deadlineMillis())
    }
}

package ru.university.taskcalendar

import android.app.NotificationManager
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalendarRoomTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun channelPresentAtStartup() {
        val notices = context.getSystemService(NotificationManager::class.java)!!
        assertNotNull(notices.getNotificationChannel(CalendarApp.REMINDER_CHANNEL))
    }

    @Test fun distinctMarksFollowMoveAndDeletion() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.taskDao()
            val draft = Task(title = "Эскиз", date = "2026-12-31")
            val a = draft.copy(id = dao.insert(draft).toInt())
            val b = draft.copy(id = dao.insert(draft.copy(title = "Картон")).toInt(), title = "Картон")
            assertEquals(2, dao.getTasksByDate(draft.date).first().size)
            assertEquals(listOf(draft.date), dao.getDatesWithTasks("2026-12-%").first())
            dao.update(a.copy(date = "2027-01-01"))
            assertEquals(listOf(b), dao.getTasksByDate(draft.date).first())
            dao.delete(b)
            assertEquals(emptyList<String>(), dao.getDatesWithTasks("2026-12-%").first())
            assertEquals(listOf("2027-01-01"), dao.getDatesWithTasks("2027-01-%").first())
        } finally {
            db.close()
        }
    }
}

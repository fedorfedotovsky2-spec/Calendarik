package ru.university.taskcalendar

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) — список всех действий, которые можно делать с таблицей tasks.
 * Мы пишем только описание (интерфейс), а код сгенерирует Room.
 */
@Dao
interface TaskDao {

    // ---------- Основные операции (нужны прямо сейчас) ----------

    /** Добавить задачу. Возвращает id, который присвоила база. */
    @Insert
    suspend fun insert(task: Task): Long

    @Update
    suspend fun update(task: Task)

    @Delete
    suspend fun delete(task: Task)

    /** Все задачи. Flow — «живой поток»: при любом изменении в таблице список придёт заново сам. */
    @Query("SELECT * FROM tasks ORDER BY date ASC, time ASC")
    fun getAllTasks(): Flow<List<Task>>

    /** Задачи за конкретный день, например "2026-10-06". */
    @Query("SELECT * FROM tasks WHERE date = :date ORDER BY time ASC")
    fun getTasksByDate(date: String): Flow<List<Task>>

    /** Одна задача по номеру. Вернёт null, если такой нет. */
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun getTaskById(id: Int): Task?

    // ---------- Эти запросы пригодятся на этапах 6–8 (писать повторно не придётся) ----------

    /** Все задачи разом (один раз, не «живым потоком»). Нужно после перезагрузки телефона. */
    @Query("SELECT * FROM tasks")
    suspend fun getAllOnce(): List<Task>

    /** Дни месяца, в которых есть задачи. monthPrefix выглядит как "2026-10-%". */
    @Query("SELECT DISTINCT date FROM tasks WHERE date LIKE :monthPrefix")
    fun getDatesWithTasks(monthPrefix: String): Flow<List<String>>

    /** Для списка: если date = "" — берём все дни, иначе только указанный. Сортировка по дате и времени. */
    @Query("SELECT * FROM tasks WHERE (:date = '' OR date = :date) ORDER BY date ASC, time ASC")
    fun filterSortedByDate(date: String): Flow<List<Task>>

    /** То же, но невыполненные сверху. */
    @Query("SELECT * FROM tasks WHERE (:date = '' OR date = :date) ORDER BY isDone ASC, date ASC, time ASC")
    fun filterUndoneFirst(date: String): Flow<List<Task>>
}
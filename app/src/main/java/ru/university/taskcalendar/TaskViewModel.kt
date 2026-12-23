package ru.university.taskcalendar

import android.app.Application
import androidx.lifecycle.SavedStateHandle
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SaveState { IDLE, BUSY, SAVED, ERROR }

@OptIn(ExperimentalCoroutinesApi::class)
class TaskViewModel(app: Application, private val saved: SavedStateHandle) : AndroidViewModel(app) {
    private val repo = TaskRepository(app)
    private val sharing = SharingStarted.WhileSubscribed(5000)
    val day = saved.getStateFlow("date", LocalDate.now().toString())

    fun choose(date: LocalDate) { saved["date"] = date.toString() }

    // Дата в паре с результатом не даёт показать старый список под новым числом.
    val tasks = day.flatMapLatest { date ->
        repo.forDay(date).map { date to it }
    }.stateIn(viewModelScope, sharing, day.value to emptyList())

    val marks = day.map { YearMonth.from(LocalDate.parse(it)) }
        .distinctUntilChanged()
        .flatMapLatest { month -> repo.marks(month.toString()).map { it.toSet() } }
        .stateIn(viewModelScope, sharing, emptySet())
    fun task(id: Int) = repo.task(id)

    private val state = MutableStateFlow(SaveState.IDLE)
    val saveState = state.asStateFlow()
    fun clearError() { state.compareAndSet(SaveState.ERROR, SaveState.IDLE) }

    fun addTask(task: Task) = save { repo.add(task) }
    fun updateTask(task: Task) = save { repo.update(task) }
    fun deleteTask(task: Task) = save { repo.delete(task) }
    fun removeFromList(task: Task) = save(close = false) { repo.delete(task) }
    fun setDone(id: Int, done: Boolean) = save(close = false) { repo.setDone(id, done) }
    fun insertExamples() = save(close = false) { repo.insertExamples() }

    // При смене конфигурации вторая Activity видит результат текущей операции.
    private fun save(close: Boolean = true, write: suspend () -> Unit) {
        if (!state.compareAndSet(SaveState.IDLE, SaveState.BUSY)) return
        viewModelScope.launch {
            try {
                write()
                state.value = if (close) SaveState.SAVED else SaveState.IDLE
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                state.value = SaveState.ERROR
            }
        }
    }
}

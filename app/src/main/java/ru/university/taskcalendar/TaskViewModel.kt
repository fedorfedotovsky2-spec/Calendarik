package ru.university.taskcalendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SaveState { IDLE, BUSY, SAVED, ERROR }

class TaskViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = TaskRepository(app)
    val tasks = repo.tasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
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

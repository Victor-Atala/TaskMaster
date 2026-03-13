package com.taskmaster.presentation.tasks.list

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.domain.model.Task
import com.taskmaster.domain.usecase.CompleteTaskUseCase
import com.taskmaster.domain.usecase.DeleteTaskUseCase
import com.taskmaster.domain.usecase.GetTasksUseCase
import com.taskmaster.domain.usecase.LogoutUseCase
import com.taskmaster.domain.usecase.SyncTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val getTasksUseCase: GetTasksUseCase,
    private val syncTasksUseCase: SyncTasksUseCase,
    private val completeTaskUseCase: CompleteTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val logoutUseCase: LogoutUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TaskListEvent>()
    val events = _events.asSharedFlow()

    init {
        observeTasks()
        sync()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            getTasksUseCase().collect { tasks ->
                _uiState.update { it.copy(tasks = tasks, isEmpty = tasks.isEmpty()) }
            }
        }
    }

    fun sync() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            syncTasksUseCase()
                .onFailure {
                    _events.emit(TaskListEvent.Error("Sin conexión. Mostrando caché local."))
                }
            _uiState.update { it.copy(isSyncing = false) }
        }
    }

    fun onCompleteTask(task: Task) {
        viewModelScope.launch {
            completeTaskUseCase(task.id)
                .onSuccess {
                    vibrate()
                    _events.emit(TaskListEvent.TaskCompleted(task.title))
                }
                .onFailure { _events.emit(TaskListEvent.Error(it.message ?: "Error")) }
        }
    }

    fun onDeleteTask(task: Task) {
        viewModelScope.launch {
            deleteTaskUseCase(task.id)
                .onSuccess { _events.emit(TaskListEvent.TaskDeleted) }
                .onFailure { _events.emit(TaskListEvent.Error(it.message ?: "Error")) }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _events.emit(TaskListEvent.LoggedOut)
        }
    }

    private fun vibrate() {
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(VibrationEffect.createOneShot(150, VibrationEffect.DEFAULT_AMPLITUDE))
    }
}

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isEmpty: Boolean = false,
    val isSyncing: Boolean = false
)

sealed class TaskListEvent {
    data class TaskCompleted(val title: String) : TaskListEvent()
    object TaskDeleted : TaskListEvent()
    data class Error(val message: String) : TaskListEvent()
    object LoggedOut : TaskListEvent()
}

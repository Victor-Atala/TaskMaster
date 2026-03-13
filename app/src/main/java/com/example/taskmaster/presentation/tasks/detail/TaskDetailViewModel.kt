package com.taskmaster.presentation.tasks.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.domain.model.Priority
import com.taskmaster.domain.model.Task
import com.taskmaster.domain.repository.TaskRepository
import com.taskmaster.domain.usecase.CreateTaskUseCase
import com.taskmaster.domain.usecase.UpdateTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val taskRepository: TaskRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // taskId = -1 → nueva tarea; >0 → editar
    private val taskId: Int = savedStateHandle["taskId"] ?: -1
    val isEditMode: Boolean get() = taskId != -1

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<TaskDetailEvent>()
    val events = _events.asSharedFlow()

    init {
        if (isEditMode) loadTask()
    }

    private fun loadTask() {
        viewModelScope.launch {
            taskRepository.getTaskById(taskId)?.let { task ->
                _uiState.update {
                    it.copy(
                        title       = task.title,
                        description = task.description,
                        priority    = task.priority,
                        category    = task.category
                    )
                }
            }
        }
    }

    fun saveTask(title: String, description: String, priority: Priority, category: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val task = Task(
                id          = if (isEditMode) taskId else 0,
                title       = title,
                description = description,
                priority    = priority,
                category    = category
            )
            val result = if (isEditMode) updateTaskUseCase(task) else createTaskUseCase(task)
            result
                .onSuccess { _events.emit(TaskDetailEvent.Saved) }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }
}

data class TaskDetailUiState(
    val title: String = "",
    val description: String = "",
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class TaskDetailEvent {
    object Saved : TaskDetailEvent()
}

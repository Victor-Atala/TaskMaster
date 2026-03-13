package com.taskmaster.domain.usecase

import com.taskmaster.domain.model.Task
import com.taskmaster.domain.repository.TaskRepository
import javax.inject.Inject

class CreateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Task> {
        if (task.title.isBlank()) {
            return Result.failure(Exception("El título es obligatorio"))
        }
        return repository.createTask(task)
    }
}

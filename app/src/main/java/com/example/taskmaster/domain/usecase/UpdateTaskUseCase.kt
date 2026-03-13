package com.taskmaster.domain.usecase

import com.taskmaster.domain.model.Task
import com.taskmaster.domain.repository.TaskRepository
import javax.inject.Inject

class UpdateTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(task: Task): Result<Task> = repository.updateTask(task)
}

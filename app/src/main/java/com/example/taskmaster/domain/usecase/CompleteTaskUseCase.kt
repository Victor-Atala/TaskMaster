package com.taskmaster.domain.usecase

import com.taskmaster.domain.model.Task
import com.taskmaster.domain.repository.TaskRepository
import javax.inject.Inject

class CompleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(id: Int): Result<Task> = repository.completeTask(id)
}

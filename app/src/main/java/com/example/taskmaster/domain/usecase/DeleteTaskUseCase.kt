package com.taskmaster.domain.usecase

import com.taskmaster.domain.repository.TaskRepository
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.deleteTask(id)
}

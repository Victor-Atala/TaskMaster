package com.taskmaster.domain.usecase

import com.taskmaster.domain.repository.TaskRepository
import javax.inject.Inject

class SyncTasksUseCase @Inject constructor(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.syncWithRemote()
}

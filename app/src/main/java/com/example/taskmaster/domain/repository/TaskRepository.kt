package com.taskmaster.domain.repository

import com.taskmaster.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Int): Task?
    suspend fun createTask(task: Task): Result<Task>
    suspend fun updateTask(task: Task): Result<Task>
    suspend fun deleteTask(id: Int): Result<Unit>
    suspend fun completeTask(id: Int): Result<Task>
    suspend fun syncWithRemote(): Result<Unit>
}

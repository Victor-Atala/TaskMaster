// data/repository/TaskRepositoryImpl.kt
package com.taskmaster.data.repository

import com.example.taskmaster.data.local.dao.TaskDao
import com.example.taskmaster.data.local.entity.TaskEntity
import com.example.taskmaster.data.remote.api.TaskApiService
import com.taskmaster.data.remote.dto.*
import com.taskmaster.domain.model.Priority
import com.taskmaster.domain.model.Task
import com.taskmaster.domain.repository.AuthRepository
import com.taskmaster.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val api: TaskApiService,
    private val dao: TaskDao,
    private val authRepository: AuthRepository
) : TaskRepository {

    companion object {
        private const val CACHE_TTL_MS = 5 * 60 * 1000L  // 5 minutos
    }

    // ── Lectura: Room como fuente de verdad, sincroniza si la caché expiró ──
    override fun getTasks(): Flow<List<Task>> =
        dao.getAllTasks().map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(id: Int): Task? =
        dao.getById(id)?.toDomain()

    // ── Sincronización REST → Room ────────────────────
    override suspend fun syncWithRemote(): Result<Unit> = runCatching {
        val token = authRepository.getToken() ?: error("No autenticado")
        val response = api.getTasks("Bearer $token")
        if (response.isSuccessful) {
            val tasks = response.body()?.map { it.toEntity() } ?: emptyList()
            dao.clearAll()
            dao.insertAll(tasks)
        } else {
            error("Error del servidor: ${response.code()}")
        }
    }

    // ── Crear tarea (REST + guarda en caché) ──────────
    override suspend fun createTask(task: Task): Result<Task> = runCatching {
        val token = authRepository.getToken() ?: error("No autenticado")
        val response = api.createTask(
            token = "Bearer $token",
            body = CreateTaskDto(
                title = task.title,
                description = task.description,
                priority = task.priority.name,
                category = task.category
            )
        )
        if (response.isSuccessful) {
            val created = response.body()!!
            dao.insert(created.toEntity())
            created.toDomain()
        } else {
            error("Error al crear: ${response.code()}")
        }
    }

    // ── Actualizar tarea ──────────────────────────────
    override suspend fun updateTask(task: Task): Result<Task> = runCatching {
        val token = authRepository.getToken() ?: error("No autenticado")
        val response = api.updateTask(
            token = "Bearer $token",
            id = task.id,
            body = UpdateTaskDto(
                title = task.title,
                description = task.description,
                priority = task.priority.name,
                category = task.category,
                isCompleted = task.isCompleted
            )
        )
        if (response.isSuccessful) {
            val updated = response.body()!!
            dao.insert(updated.toEntity())
            updated.toDomain()
        } else {
            error("Error al actualizar: ${response.code()}")
        }
    }

    // ── Eliminar tarea ────────────────────────────────
    override suspend fun deleteTask(id: Int): Result<Unit> = runCatching {
        val token = authRepository.getToken() ?: error("No autenticado")
        val response = api.deleteTask("Bearer $token", id)
        if (response.isSuccessful) {
            dao.deleteById(id)
        } else {
            error("Error al eliminar: ${response.code()}")
        }
    }

    // ── Completar tarea ───────────────────────────────
    override suspend fun completeTask(id: Int): Result<Task> = runCatching {
        val token = authRepository.getToken() ?: error("No autenticado")
        val response = api.completeTask("Bearer $token", id)
        if (response.isSuccessful) {
            val completed = response.body()!!
            dao.insert(completed.toEntity())
            completed.toDomain()
        } else {
            error("Error al completar: ${response.code()}")
        }
    }

    // ── Mappers ───────────────────────────────────────
    private fun TaskDto.toEntity() = TaskEntity(
        id = id, title = title, description = description,
        priority = priority, category = category,
        isCompleted = isCompleted, userId = userId,
        createdAt = createdAt, updatedAt = updatedAt
    )

    private fun TaskDto.toDomain() = Task(
        id = id, title = title, description = description,
        priority = Priority.valueOf(priority),
        category = category, isCompleted = isCompleted,
        userId = userId, createdAt = createdAt, updatedAt = updatedAt
    )

    private fun TaskEntity.toDomain() = Task(
        id = id, title = title, description = description,
        priority = Priority.valueOf(priority),
        category = category, isCompleted = isCompleted,
        userId = userId, createdAt = createdAt, updatedAt = updatedAt
    )
}

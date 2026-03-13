package com.example.taskmaster.data.remote.api

import com.taskmaster.data.remote.dto.AuthResponseDto
import com.taskmaster.data.remote.dto.CreateTaskDto
import com.taskmaster.data.remote.dto.LoginRequestDto
import com.taskmaster.data.remote.dto.RegisterRequestDto
import com.taskmaster.data.remote.dto.TaskDto
import com.taskmaster.data.remote.dto.UpdateTaskDto

interface TaskApiService {

    // ── AUTH ──────────────────────────────────────────
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): Response<AuthResponseDto>

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): Response<AuthResponseDto>

    // ── TASKS (CRUD) ──────────────────────────────────
    @GET("tasks")
    suspend fun getTasks(
        @Header("Authorization") token: String,
        @Query("completed") completed: Boolean? = null,
        @Query("category") category: String? = null
    ): Response<List<TaskDto>>

    @GET("tasks/{id}")
    suspend fun getTaskById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<TaskDto>

    @POST("tasks")
    suspend fun createTask(
        @Header("Authorization") token: String,
        @Body body: CreateTaskDto
    ): Response<TaskDto>

    @PUT("tasks/{id}")
    suspend fun updateTask(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body body: UpdateTaskDto
    ): Response<TaskDto>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<Unit>

    @PATCH("tasks/{id}/complete")
    suspend fun completeTask(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<TaskDto>
}
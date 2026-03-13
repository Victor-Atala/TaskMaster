// data/remote/dto/Dtos.kt
package com.taskmaster.data.remote.dto

import com.google.gson.annotations.SerializedName

// ── Auth ──────────────────────────────────────────────
data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RegisterRequestDto(
    val name: String,
    val email: String,
    val password: String
)

data class AuthResponseDto(
    val token: String,
    val user: UserDto
)

data class UserDto(
    val id: Int,
    val name: String,
    val email: String
)

// ── Task ──────────────────────────────────────────────
data class TaskDto(
    val id: Int,
    val title: String,
    val description: String,
    val priority: String,           // "LOW" | "MEDIUM" | "HIGH"
    val category: String,
    @SerializedName("is_completed")
    val isCompleted: Boolean,
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class CreateTaskDto(
    val title: String,
    val description: String,
    val priority: String = "MEDIUM",
    val category: String = "General"
)

data class UpdateTaskDto(
    val title: String,
    val description: String,
    val priority: String,
    val category: String,
    @SerializedName("is_completed")
    val isCompleted: Boolean
)

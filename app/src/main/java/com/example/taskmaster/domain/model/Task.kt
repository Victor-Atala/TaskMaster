package com.taskmaster.domain.model

data class Task(
    val id: Int = 0,
    val title: String,
    val description: String,
    val priority: Priority = Priority.MEDIUM,
    val category: String = "General",
    val isCompleted: Boolean = false,
    val userId: Int? = null,
    val createdAt: String = "",
    val updatedAt: String = ""
)

enum class Priority(val label: String) {
    LOW("Baja"),
    MEDIUM("Media"),
    HIGH("Alta")
}

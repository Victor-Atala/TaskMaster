package com.example.taskmaster.data.local.entity

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val description: String,
    val priority: String,
    val category: String,
    val isCompleted: Boolean,
    val userId: Int?,
    val createdAt: String,
    val updatedAt: String,
    val cachedAt: Long = System.currentTimeMillis()   // para invalidar caché
)
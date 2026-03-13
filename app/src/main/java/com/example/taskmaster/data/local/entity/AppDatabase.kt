package com.example.taskmaster.data.local.entity

import com.example.taskmaster.data.local.dao.TaskDao
import com.example.taskmaster.data.local.entity.TaskEntity

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
package com.taskmaster.di

import com.taskmaster.data.repository.AuthRepositoryImpl
import com.taskmaster.data.repository.TaskRepositoryImpl
import com.taskmaster.domain.repository.AuthRepository
import com.taskmaster.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}

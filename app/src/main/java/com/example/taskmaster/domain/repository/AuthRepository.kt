package com.taskmaster.domain.repository

import com.taskmaster.domain.model.AuthResponse
import com.taskmaster.domain.model.LoginRequest
import com.taskmaster.domain.model.RegisterRequest

interface AuthRepository {
    suspend fun login(request: LoginRequest): Result<AuthResponse>
    suspend fun register(request: RegisterRequest): Result<AuthResponse>
    suspend fun logout()
    suspend fun getToken(): String?
    suspend fun isLoggedIn(): Boolean
}

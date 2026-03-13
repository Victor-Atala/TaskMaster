package com.taskmaster.domain.usecase

import com.taskmaster.domain.model.AuthResponse
import com.taskmaster.domain.model.RegisterRequest
import com.taskmaster.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String
    ): Result<AuthResponse> = repository.register(RegisterRequest(name, email, password))
}

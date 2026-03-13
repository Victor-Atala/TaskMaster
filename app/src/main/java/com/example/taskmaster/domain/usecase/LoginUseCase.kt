package com.taskmaster.domain.usecase

import com.taskmaster.domain.model.AuthResponse
import com.taskmaster.domain.model.LoginRequest
import com.taskmaster.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<AuthResponse> =
        repository.login(LoginRequest(email, password))
}

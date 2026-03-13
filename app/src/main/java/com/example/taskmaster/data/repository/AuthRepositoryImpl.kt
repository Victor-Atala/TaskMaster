// data/repository/AuthRepositoryImpl.kt
package com.taskmaster.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.taskmaster.data.remote.api.TaskApiService
import com.taskmaster.data.remote.dto.LoginRequestDto
import com.taskmaster.data.remote.dto.RegisterRequestDto
import com.taskmaster.domain.model.AuthResponse
import com.taskmaster.domain.model.LoginRequest
import com.taskmaster.domain.model.RegisterRequest
import com.taskmaster.domain.model.User
import com.taskmaster.domain.repository.AuthRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

private val Context.dataStore by preferencesDataStore("auth_prefs")

class AuthRepositoryImpl @Inject constructor(
    private val api: TaskApiService,
    @ApplicationContext private val context: Context
) : AuthRepository {

    companion object {
        private val KEY_TOKEN = stringPreferencesKey("token")
        private val KEY_USER_ID = stringPreferencesKey("user_id")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_USER_EMAIL = stringPreferencesKey("user_email")
    }

    override suspend fun login(request: LoginRequest): Result<AuthResponse> = runCatching {
        val response = api.login(LoginRequestDto(request.email, request.password))
        if (response.isSuccessful) {
            val body = response.body()!!
            // Persiste token en DataStore
            context.dataStore.edit { prefs ->
                prefs[KEY_TOKEN]      = body.token
                prefs[KEY_USER_ID]    = body.user.id.toString()
                prefs[KEY_USER_NAME]  = body.user.name
                prefs[KEY_USER_EMAIL] = body.user.email
            }
            AuthResponse(
                token = body.token,
                user = User(id = body.user.id, name = body.user.name, email = body.user.email)
            )
        } else {
            error("Credenciales incorrectas (${response.code()})")
        }
    }

    override suspend fun register(request: RegisterRequest): Result<AuthResponse> = runCatching {
        val response = api.register(
            RegisterRequestDto(request.name, request.email, request.password)
        )
        if (response.isSuccessful) {
            val body = response.body()!!
            context.dataStore.edit { prefs ->
                prefs[KEY_TOKEN]      = body.token
                prefs[KEY_USER_ID]    = body.user.id.toString()
                prefs[KEY_USER_NAME]  = body.user.name
                prefs[KEY_USER_EMAIL] = body.user.email
            }
            AuthResponse(
                token = body.token,
                user = User(id = body.user.id, name = body.user.name, email = body.user.email)
            )
        } else {
            error("Error al registrar (${response.code()})")
        }
    }

    override suspend fun logout() {
        context.dataStore.edit { it.clear() }
    }

    override suspend fun getToken(): String? =
        context.dataStore.data.first()[KEY_TOKEN]

    override suspend fun isLoggedIn(): Boolean =
        getToken()?.isNotBlank() == true
}

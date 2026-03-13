package com.taskmaster.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<RegisterEvent>()
    val events = _events.asSharedFlow()

    fun register(name: String, email: String, password: String, confirmPassword: String) {
        if (!validateInputs(name, email, password, confirmPassword)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            registerUseCase(name, email, password)
                .onSuccess { _events.emit(RegisterEvent.Success) }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    private fun validateInputs(
        name: String, email: String, password: String, confirm: String
    ): Boolean {
        return when {
            name.isBlank() -> {
                _uiState.update { it.copy(error = "Ingresa tu nombre") }; false
            }
            email.isBlank() -> {
                _uiState.update { it.copy(error = "Ingresa tu correo") }; false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _uiState.update { it.copy(error = "Correo no válido") }; false
            }
            password.length < 6 -> {
                _uiState.update { it.copy(error = "Mínimo 6 caracteres") }; false
            }
            password != confirm -> {
                _uiState.update { it.copy(error = "Las contraseñas no coinciden") }; false
            }
            else -> true
        }
    }
}

data class RegisterUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed class RegisterEvent {
    object Success : RegisterEvent()
}

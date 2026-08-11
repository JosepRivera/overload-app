package com.rivera.overload.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rivera.overload.auth.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update {
        it.copy(name = value, nameError = null, formError = null)
    }

    fun onEmailChange(value: String) = _uiState.update {
        it.copy(email = value, emailError = null, formError = null)
    }

    fun onPasswordChange(value: String) = _uiState.update {
        it.copy(password = value, passwordError = null, formError = null)
    }

    fun submit() {
        val state = _uiState.value
        if (!state.canSubmit) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    nameError = null,
                    emailError = null,
                    passwordError = null,
                    formError = null,
                )
            }

            authRepository.register(state.email, state.name, state.password)
                .onSuccess { _uiState.update { s -> s.copy(isSubmitting = false) } }
                .onFailure { error ->
                    val fields = error.toFieldErrors()
                    _uiState.update { s ->
                        s.copy(
                            isSubmitting = false,
                            nameError = fields[FIELD_NAME],
                            emailError = fields[FIELD_EMAIL],
                            passwordError = fields[FIELD_PASSWORD],
                            formError = error.toFormError(),
                        )
                    }
                }
        }
    }
}

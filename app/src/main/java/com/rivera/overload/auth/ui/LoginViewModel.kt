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

/**
 * Unidirectional data flow: the UI sends events, the ViewModel processes them
 * and exposes one immutable state that the UI observes.
 *
 * Success is not signalled here on purpose. Saving the tokens updates the
 * session flow, and the app root reacts to that: one source of truth.
 *
 * There is no local format validation either. The backend owns those rules and
 * returns per-field messages, so duplicating them here would only create a
 * second source of truth that can drift.
 */
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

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
                    emailError = null,
                    passwordError = null,
                    formError = null,
                )
            }

            authRepository.login(state.email, state.password)
                .onSuccess { _uiState.update { s -> s.copy(isSubmitting = false) } }
                .onFailure { error ->
                    val fields = error.toFieldErrors()
                    _uiState.update { s ->
                        s.copy(
                            isSubmitting = false,
                            emailError = fields[FIELD_EMAIL],
                            passwordError = fields[FIELD_PASSWORD],
                            formError = error.toFormError(),
                        )
                    }
                }
        }
    }
}

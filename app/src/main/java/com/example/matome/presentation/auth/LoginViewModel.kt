package com.example.matome.presentation.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.R
import com.example.matome.domain.repository.AuthRepository
import com.google.firebase.FirebaseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MIN_PASSWORD_LENGTH = 6

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null, errorRes = null) }

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, emailError = null, errorRes = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null, errorRes = null) }

    fun onToggleMode() = _uiState.update {
        it.copy(isSignInMode = !it.isSignInMode, nameError = null, passwordError = null, errorRes = null)
    }

    fun onSubmit() {
        val state = _uiState.value
        if (state.isLoading) return

        val name = state.name.trim()
        val email = state.email.trim()
        val nameError = if (!state.isSignInMode && name.isEmpty()) R.string.error_name_required else null
        val emailError = when {
            email.isEmpty() -> R.string.error_email_required
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> R.string.error_email_invalid
            else -> null
        }
        val passwordError = when {
            state.password.isEmpty() -> R.string.error_password_required
            !state.isSignInMode && state.password.length < MIN_PASSWORD_LENGTH -> R.string.error_password_short
            else -> null
        }
        if (nameError != null || emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(nameError = nameError, emailError = emailError, passwordError = passwordError)
            }
            return
        }

        _uiState.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            try {
                if (state.isSignInMode) {
                    authRepository.signIn(email, state.password)
                } else {
                    authRepository.signUp(name, email, state.password)
                }
                _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
            } catch (e: FirebaseException) {
                _uiState.update { it.copy(isLoading = false, errorRes = e.toAuthMessageRes()) }
            }
        }
    }
}

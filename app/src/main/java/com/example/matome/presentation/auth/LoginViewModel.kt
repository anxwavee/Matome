package com.example.matome.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.repository.AuthRepository
import com.google.firebase.FirebaseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, errorRes = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, errorRes = null) }

    fun onToggleMode() = _uiState.update { it.copy(isSignInMode = !it.isSignInMode, errorRes = null) }

    fun onSubmit() {
        val state = _uiState.value
        if (!state.canSubmit) return
        _uiState.update { it.copy(isLoading = true, errorRes = null) }

        viewModelScope.launch {
            try {
                if (state.isSignInMode) {
                    authRepository.signIn(state.email.trim(), state.password)
                } else {
                    authRepository.signUp(state.email.trim(), state.password)
                }
                _uiState.update { it.copy(isLoading = false, isSignedIn = true) }
            } catch (e: FirebaseException) {
                _uiState.update { it.copy(isLoading = false, errorRes = e.toUserMessageRes()) }
            }
        }
    }
}

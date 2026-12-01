package com.example.matome.presentation.auth

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isSignInMode: Boolean = true,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSignedIn: Boolean = false,
) {
    val canSubmit: Boolean get() = !isLoading && email.isNotBlank() && password.isNotEmpty()
}

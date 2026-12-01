package com.example.matome.presentation.auth

import androidx.annotation.StringRes

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isSignInMode: Boolean = true,
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    val isSignedIn: Boolean = false,
) {
    val canSubmit: Boolean get() = !isLoading && email.isNotBlank() && password.isNotEmpty()
}

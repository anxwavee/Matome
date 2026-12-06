package com.example.matome.presentation.auth

import androidx.annotation.StringRes

data class LoginUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isSignInMode: Boolean = true,
    val isLoading: Boolean = false,
    @StringRes val nameError: Int? = null,
    @StringRes val emailError: Int? = null,
    @StringRes val passwordError: Int? = null,
    @StringRes val errorRes: Int? = null,
    val isSignedIn: Boolean = false,
)

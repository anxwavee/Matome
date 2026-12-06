package com.example.matome.presentation.auth

import androidx.annotation.StringRes
import com.example.matome.R
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

@StringRes
fun Throwable.toAuthMessageRes(): Int = when (this) {
    is FirebaseAuthWeakPasswordException -> R.string.error_password_short
    is FirebaseAuthInvalidCredentialsException -> R.string.auth_error_wrong_credentials
    is FirebaseAuthInvalidUserException -> R.string.auth_error_wrong_credentials
    is FirebaseAuthUserCollisionException -> R.string.auth_error_email_used
    is FirebaseAuthRecentLoginRequiredException -> R.string.auth_error_recent_login
    is FirebaseNetworkException -> R.string.error_network
    else -> R.string.error_generic
}

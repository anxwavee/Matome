package com.example.matome.presentation.settings

import android.graphics.Bitmap
import androidx.annotation.StringRes
import com.example.matome.domain.model.ThemeMode

data class SettingsUiState(
    val userName: String = "",
    val email: String = "",
    val themeMode: ThemeMode = ThemeMode.System,
    val showActivity: Boolean = true,
    val photo: Bitmap? = null,
    val isPhotoLoading: Boolean = false,
    @StringRes val photoErrorRes: Int? = null,
    val isDeletingAccount: Boolean = false,
    @StringRes val accountErrorRes: Int? = null,
    val isSignedOut: Boolean = false,
)

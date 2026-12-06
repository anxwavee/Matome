package com.example.matome.presentation.settings

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.R
import com.example.matome.domain.model.ThemeMode
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.domain.repository.SettingsRepository
import com.example.matome.presentation.auth.toAuthMessageRes
import com.google.firebase.FirebaseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val localState = MutableStateFlow(
        SettingsUiState(
            userName = authRepository.currentUserName.orEmpty(),
            email = authRepository.currentEmail.orEmpty(),
        )
    )

    val uiState: StateFlow<SettingsUiState> = combine(localState, settingsRepository.settings) { local, settings ->
        local.copy(themeMode = settings.themeMode, showActivity = settings.showActivity)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), localState.value)

    fun onThemeModeSelected(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onShowActivityChange(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowActivity(show) }
    }

    fun onAvatarTapped(): Boolean {
        if (localState.value.isPhotoLoading) return false
        localState.update { it.copy(isPhotoLoading = true, photoErrorRes = null) }
        return true
    }

    fun onPermissionResult(granted: Boolean): Boolean {
        if (!granted) {
            localState.update {
                it.copy(isPhotoLoading = false, photoErrorRes = R.string.profile_photo_error_permission_denied)
            }
        }
        return granted
    }

    fun onPhotoResult(bitmap: Bitmap?) {
        localState.update {
            if (bitmap != null) {
                it.copy(photo = bitmap, isPhotoLoading = false, photoErrorRes = null)
            } else {
                it.copy(isPhotoLoading = false, photoErrorRes = R.string.profile_photo_error_cancelled)
            }
        }
    }

    fun onCameraUnavailable() {
        localState.update { it.copy(isPhotoLoading = false, photoErrorRes = R.string.profile_photo_error_no_camera) }
    }

    fun onSignOut() {
        authRepository.signOut()
        localState.update { it.copy(isSignedOut = true) }
    }

    fun onDeleteAccount() {
        localState.update { it.copy(isDeletingAccount = true, accountErrorRes = null) }
        viewModelScope.launch {
            try {
                authRepository.deleteAccount()
                localState.update { it.copy(isDeletingAccount = false, isSignedOut = true) }
            } catch (e: FirebaseException) {
                localState.update { it.copy(isDeletingAccount = false, accountErrorRes = e.toAuthMessageRes()) }
            }
        }
    }

    fun onAccountErrorShown() {
        localState.update { it.copy(accountErrorRes = null) }
    }
}

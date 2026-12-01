package com.example.matome.ui.profile

import android.graphics.Bitmap
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import com.example.matome.R
import com.example.matome.domain.repository.AuthRepository

data class ProfilePhotoUiState(
    val photo: Bitmap? = null,
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    val currentEmail: String? get() = authRepository.currentEmail

    fun onSignOut() = authRepository.signOut()

    private val _uiState = MutableStateFlow(ProfilePhotoUiState())
    val uiState: StateFlow<ProfilePhotoUiState> = _uiState.asStateFlow()

    fun onAvatarTapped(): Boolean {
        if (_uiState.value.isLoading) return false
        _uiState.update { it.copy(isLoading = true, errorRes = null) }
        return true
    }

    fun onPermissionResult(granted: Boolean): Boolean {
        if (!granted) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorRes = R.string.profile_photo_error_permission_denied,
                )
            }
        }
        return granted
    }

    fun onPhotoResult(bitmap: Bitmap?) {
        _uiState.update {
            if (bitmap != null) {
                it.copy(photo = bitmap, isLoading = false, errorRes = null)
            } else {
                it.copy(isLoading = false, errorRes = R.string.profile_photo_error_cancelled)
            }
        }
    }

    fun onCameraUnavailable() {
        _uiState.update { it.copy(isLoading = false, errorRes = R.string.profile_photo_error_no_camera) }
    }
}

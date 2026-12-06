package com.example.matome.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.model.ThemeMode
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.domain.repository.SettingsRepository
import com.example.matome.presentation.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class MainViewModel(
    authRepository: AuthRepository,
    settingsRepository: SettingsRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {

    val startDestination: String =
        if (authRepository.currentUserId != null) Routes.HOME else Routes.LOGIN

    val themeMode: StateFlow<ThemeMode> = settingsRepository.settings
        .map { it.themeMode }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.System)

    fun onScreenChanged(route: String) {
        analytics.logScreen(route)
    }
}

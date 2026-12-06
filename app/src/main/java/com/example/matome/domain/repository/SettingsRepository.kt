package com.example.matome.domain.repository

import com.example.matome.domain.model.ThemeMode
import com.example.matome.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setShowActivity(show: Boolean)
}

package com.example.matome.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.matome.domain.model.ThemeMode
import com.example.matome.domain.model.UserSettings
import com.example.matome.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    override val settings: Flow<UserSettings> = context.dataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            UserSettings(
                themeMode = ThemeMode.entries.find { it.name == prefs[THEME_MODE] } ?: ThemeMode.System,
                showActivity = prefs[SHOW_ACTIVITY] ?: true,
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[THEME_MODE] = mode.name }
    }

    override suspend fun setShowActivity(show: Boolean) {
        context.dataStore.edit { it[SHOW_ACTIVITY] = show }
    }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SHOW_ACTIVITY = booleanPreferencesKey("show_activity")
    }
}

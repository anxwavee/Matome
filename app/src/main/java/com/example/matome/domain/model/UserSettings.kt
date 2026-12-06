package com.example.matome.domain.model

enum class ThemeMode { System, Light, Dark }

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.System,
    val showActivity: Boolean = true,
)

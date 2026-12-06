package com.example.matome.presentation

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.domain.model.ThemeMode
import com.example.matome.presentation.navigation.MatomeNavHost
import com.example.matome.presentation.theme.MatomeTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun MatomeRoot(viewModel: MainViewModel = koinViewModel()) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    MatomeTheme(darkTheme = darkTheme) {
        MatomeNavHost(
            startDestination = viewModel.startDestination,
            onScreenChanged = viewModel::onScreenChanged,
        )
    }
}

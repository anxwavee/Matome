package com.example.matome.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.matome.domain.repository.AnalyticsRepository
import org.koin.compose.koinInject

@Composable
fun TrackScreen(name: String, analytics: AnalyticsRepository = koinInject()) {
    LaunchedEffect(name) { analytics.logScreen(name) }
}

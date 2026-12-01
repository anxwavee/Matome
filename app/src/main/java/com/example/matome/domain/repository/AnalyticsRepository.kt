package com.example.matome.domain.repository

interface AnalyticsRepository {
    fun logScreen(screenName: String)
    fun logTaskCreated(title: String)
    fun logTaskCompleted(isUrgent: Boolean)
}

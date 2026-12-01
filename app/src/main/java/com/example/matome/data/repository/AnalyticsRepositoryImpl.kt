package com.example.matome.data.repository

import com.example.matome.domain.repository.AnalyticsRepository
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

class AnalyticsRepositoryImpl(
    private val analytics: FirebaseAnalytics,
) : AnalyticsRepository {

    override fun logScreen(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    override fun logTaskCreated(title: String) {
        analytics.logEvent("task_created") {
            param("length", if (title.length > 50) "long" else "short")
        }
    }

    override fun logTaskCompleted(isUrgent: Boolean) {
        analytics.logEvent("task_completed") {
            param("urgent", if (isUrgent) "yes" else "no")
        }
    }
}

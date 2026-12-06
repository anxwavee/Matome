package com.example.matome.domain.usecase

import com.example.matome.domain.model.Task
import com.example.matome.domain.model.isUrgent
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.TaskRepository

class ToggleTaskCompletedUseCase(
    private val repository: TaskRepository,
    private val analytics: AnalyticsRepository,
) {

    operator fun invoke(task: Task) {
        val completed = !task.isCompleted
        repository.setCompleted(task.id, completed)
        if (completed) {
            analytics.logTaskCompleted(task.isUrgent())
        }
    }
}

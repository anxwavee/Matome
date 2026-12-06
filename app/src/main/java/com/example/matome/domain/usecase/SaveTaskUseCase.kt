package com.example.matome.domain.usecase

import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.TaskRepository

class SaveTaskUseCase(
    private val repository: TaskRepository,
    private val analytics: AnalyticsRepository,
) {

    operator fun invoke(task: Task) {
        val cleanTask = task.copy(title = task.title.trim(), description = task.description.trim())
        if (cleanTask.id.isEmpty()) {
            repository.addTask(cleanTask)
            analytics.logTaskCreated(cleanTask.title)
        } else {
            repository.updateTask(cleanTask)
        }
    }
}

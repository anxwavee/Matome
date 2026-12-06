package com.example.matome.domain.usecase

import com.example.matome.domain.model.Task
import com.example.matome.domain.model.TaskFilter
import com.example.matome.domain.model.daysLeft
import com.example.matome.domain.model.isUrgent
import com.example.matome.domain.model.sortedForList
import com.example.matome.domain.model.todayDate

class FilterTasksUseCase {

    operator fun invoke(
        tasks: List<Task>,
        query: String,
        filter: TaskFilter,
        today: Long = todayDate(),
    ): List<Task> {
        val byFilter = when (filter) {
            TaskFilter.All -> tasks
            TaskFilter.Urgent -> tasks.filter { it.isUrgent(today) }
            TaskFilter.Today -> tasks.filter { !it.isCompleted && it.daysLeft(today) == 0 }
            TaskFilter.Done -> tasks.filter { it.isCompleted }
        }
        val text = query.trim()
        val bySearch = if (text.isEmpty()) {
            byFilter
        } else {
            byFilter.filter {
                it.title.contains(text, ignoreCase = true) || it.description.contains(text, ignoreCase = true)
            }
        }
        return bySearch.sortedForList()
    }
}

// P
package com.example.matome.presentation.tasks

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task

enum class TaskFilter(val label: String) {
    All("All"),
    Urgent("Urgent"),
    Today("Today"),
    Done("Done"),
}

sealed interface TasksUiState {
    data object Loading : TasksUiState
    data class Success(
        val tasks: List<Task>,
        val courses: List<Course>,
        val searchQuery: String = "",
        val selectedFilter: TaskFilter = TaskFilter.All,
    ) : TasksUiState
    data class Error(@StringRes val messageRes: Int) : TasksUiState
}
package com.example.matome.presentation.tasks

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.TaskFilter

sealed interface TasksUiState {
    data object Loading : TasksUiState
    data class Error(@StringRes val messageRes: Int) : TasksUiState
    data class Success(
        val tasks: List<Task>,
        val courses: List<Course>,
        val searchQuery: String,
        val selectedFilter: TaskFilter,
        val hasAnyTasks: Boolean,
    ) : TasksUiState
}

sealed interface TasksEvent {
    data class TaskDeleted(val task: Task) : TasksEvent
}

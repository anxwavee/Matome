package com.example.matome.presentation.taskdetail

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState
    data object NotFound : TaskDetailUiState
    data object Deleted : TaskDetailUiState
    data class Error(@StringRes val messageRes: Int) : TaskDetailUiState
    data class Success(val task: Task, val course: Course?) : TaskDetailUiState
}

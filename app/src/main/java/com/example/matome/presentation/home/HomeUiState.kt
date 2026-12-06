package com.example.matome.presentation.home

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task

data class CourseItem(val course: Course, val progress: Float)

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Error(@StringRes val messageRes: Int) : HomeUiState
    data class Success(
        val userName: String,
        val showActivity: Boolean,
        val activity: List<Int>,
        val courses: List<CourseItem>,
        val todayTasks: List<Task>,
        val weekTasks: List<Task>,
    ) : HomeUiState
}

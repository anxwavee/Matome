package com.example.matome.presentation.course

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task

sealed interface CourseDetailUiState {
    data object Loading : CourseDetailUiState
    data object NotFound : CourseDetailUiState
    data object Deleted : CourseDetailUiState
    data class Error(@StringRes val messageRes: Int) : CourseDetailUiState
    data class Success(val course: Course, val progress: Float, val tasks: List<Task>) : CourseDetailUiState
}

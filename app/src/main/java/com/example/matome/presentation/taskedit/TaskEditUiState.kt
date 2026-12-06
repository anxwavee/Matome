package com.example.matome.presentation.taskedit

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course

data class TaskEditUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val loadErrorRes: Int? = null,
    val title: String = "",
    val description: String = "",
    val courseId: String? = null,
    val dueDate: Long? = null,
    val courses: List<Course> = emptyList(),
    @StringRes val titleError: Int? = null,
    val isSaved: Boolean = false,
)

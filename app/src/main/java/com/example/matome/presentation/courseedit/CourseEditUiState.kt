package com.example.matome.presentation.courseedit

import androidx.annotation.StringRes
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor

val courseCovers = listOf("cover_android", "cover_ml", "cover_algorithms", "cover_databases")

data class CourseEditUiState(
    val isEditing: Boolean = false,
    val isLoading: Boolean = false,
    @StringRes val loadErrorRes: Int? = null,
    val name: String = "",
    val teacher: String = "",
    val room: String = "",
    val color: CourseColor = CourseColor.Blue,
    val cover: String = courseCovers.last(),
    @StringRes val nameError: Int? = null,
    val catalog: List<Course> = emptyList(),
    val isCatalogLoading: Boolean = false,
    val catalogFailed: Boolean = false,
    val isSaved: Boolean = false,
)

package com.example.matome.presentation.courseedit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.usecase.SaveCourseUseCase
import com.example.matome.presentation.tasks.toTasksMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "CourseEditViewModel"
const val MAX_COURSE_NAME_LENGTH = 50

class CourseEditViewModel(
    private val courseId: String,
    private val courseRepository: CourseRepository,
    private val saveCourse: SaveCourseUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        CourseEditUiState(isEditing = courseId.isNotEmpty(), isLoading = courseId.isNotEmpty())
    )
    val uiState: StateFlow<CourseEditUiState> = _uiState.asStateFlow()

    init {
        if (courseId.isNotEmpty()) {
            loadCourse()
        } else {
            viewModelScope.launch {
                courseRepository.observeCatalog()
                    .catch { e -> Log.e(TAG, "catalog failed", e) }
                    .collect { catalog -> _uiState.update { it.copy(catalog = catalog) } }
            }
            refreshCatalog()
        }
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, nameError = null) }

    fun onTeacherChange(value: String) = _uiState.update { it.copy(teacher = value) }

    fun onRoomChange(value: String) = _uiState.update { it.copy(room = value) }

    fun onColorSelected(color: CourseColor) = _uiState.update { it.copy(color = color) }

    fun onCoverSelected(cover: String) = _uiState.update { it.copy(cover = cover) }

    fun onCatalogCourseSelected(course: Course) = _uiState.update {
        it.copy(
            name = course.name,
            teacher = course.teacher,
            room = course.room,
            color = course.color,
            cover = course.cover,
            nameError = null,
        )
    }

    fun onRetryCatalog() = refreshCatalog()

    fun onRetryLoad() = loadCourse()

    fun onSave() {
        val state = _uiState.value
        val name = state.name.trim()
        val nameError = when {
            name.isEmpty() -> R.string.error_course_name_required
            name.length > MAX_COURSE_NAME_LENGTH -> R.string.error_course_name_too_long
            else -> null
        }
        if (nameError != null) {
            _uiState.update { it.copy(nameError = nameError) }
            return
        }

        saveCourse(
            Course(
                id = courseId,
                name = name,
                teacher = state.teacher,
                room = state.room,
                color = state.color,
                cover = state.cover,
            )
        )
        _uiState.update { it.copy(isSaved = true) }
    }

    private fun refreshCatalog() {
        _uiState.update { it.copy(isCatalogLoading = true, catalogFailed = false) }
        viewModelScope.launch {
            val success = courseRepository.refreshCatalog()
            _uiState.update { it.copy(isCatalogLoading = false, catalogFailed = !success) }
        }
    }

    private fun loadCourse() {
        _uiState.update { it.copy(isLoading = true, loadErrorRes = null) }
        viewModelScope.launch {
            try {
                val course = courseRepository.getCourse(courseId)
                if (course == null) {
                    _uiState.update { it.copy(isLoading = false, loadErrorRes = R.string.course_not_found_title) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = course.name,
                            teacher = course.teacher,
                            room = course.room,
                            color = course.color,
                            cover = course.cover.ifEmpty { courseCovers.last() },
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "could not load course $courseId", e)
                _uiState.update { it.copy(isLoading = false, loadErrorRes = e.toTasksMessageRes()) }
            }
        }
    }
}

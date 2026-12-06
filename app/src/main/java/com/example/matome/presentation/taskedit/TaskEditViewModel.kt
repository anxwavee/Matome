package com.example.matome.presentation.taskedit

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.R
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.SaveTaskUseCase
import com.example.matome.presentation.tasks.toTasksMessageRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "TaskEditViewModel"
const val MAX_TITLE_LENGTH = 80

class TaskEditViewModel(
    private val taskId: String,
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository,
    private val saveTask: SaveTaskUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        TaskEditUiState(isEditing = taskId.isNotEmpty(), isLoading = taskId.isNotEmpty())
    )
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            courseRepository.observeCourses()
                .catch { e -> Log.e(TAG, "courses failed", e) }
                .collect { courses -> _uiState.update { it.copy(courses = courses) } }
        }
        if (taskId.isNotEmpty()) {
            loadTask()
        }
    }

    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value, titleError = null) }

    fun onDescriptionChange(value: String) = _uiState.update { it.copy(description = value) }

    fun onCourseSelected(courseId: String?) = _uiState.update { it.copy(courseId = courseId) }

    fun onDueDateSelected(date: Long?) = _uiState.update { it.copy(dueDate = date) }

    fun onRetryLoad() = loadTask()

    fun onSave() {
        val state = _uiState.value
        val title = state.title.trim()
        val titleError = when {
            title.isEmpty() -> R.string.error_title_required
            title.length > MAX_TITLE_LENGTH -> R.string.error_title_too_long
            else -> null
        }
        if (titleError != null) {
            _uiState.update { it.copy(titleError = titleError) }
            return
        }

        saveTask(
            Task(
                id = taskId,
                courseId = state.courseId,
                title = title,
                description = state.description,
                dueDate = state.dueDate,
            )
        )
        _uiState.update { it.copy(isSaved = true) }
    }

    private fun loadTask() {
        _uiState.update { it.copy(isLoading = true, loadErrorRes = null) }
        viewModelScope.launch {
            try {
                val task = taskRepository.getTask(taskId)
                if (task == null) {
                    _uiState.update { it.copy(isLoading = false, loadErrorRes = R.string.task_not_found_title) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            title = task.title,
                            description = task.description,
                            courseId = task.courseId,
                            dueDate = task.dueDate,
                        )
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "could not load task $taskId", e)
                _uiState.update { it.copy(isLoading = false, loadErrorRes = e.toTasksMessageRes()) }
            }
        }
    }
}

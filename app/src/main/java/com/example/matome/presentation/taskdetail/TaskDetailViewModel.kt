package com.example.matome.presentation.taskdetail

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.ToggleTaskCompletedUseCase
import com.example.matome.presentation.tasks.toTasksMessageRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

private const val TAG = "TaskDetailViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class TaskDetailViewModel(
    private val taskId: String,
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository,
    private val toggleTaskCompleted: ToggleTaskCompletedUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    private val isDeleted = MutableStateFlow(false)

    val uiState: StateFlow<TaskDetailUiState> = retryTrigger
        .flatMapLatest {
            combine(
                taskRepository.observeTask(taskId),
                courseRepository.observeCourses(),
                isDeleted,
            ) { task, courses, deleted ->
                when {
                    deleted -> TaskDetailUiState.Deleted
                    task == null -> TaskDetailUiState.NotFound
                    else -> TaskDetailUiState.Success(task, courses.find { it.id == task.courseId })
                }
            }
                .onStart { emit(TaskDetailUiState.Loading) }
                .catch { e ->
                    Log.e(TAG, "task $taskId failed", e)
                    emit(TaskDetailUiState.Error(e.toTasksMessageRes()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailUiState.Loading)

    fun onRetry() {
        retryTrigger.value++
    }

    fun onToggleCompleted() {
        val state = uiState.value
        if (state is TaskDetailUiState.Success) {
            toggleTaskCompleted(state.task)
        }
    }

    fun onDelete() {
        taskRepository.deleteTask(taskId)
        isDeleted.value = true
    }
}

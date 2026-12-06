package com.example.matome.presentation.course

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.progressFor
import com.example.matome.domain.model.sortedForList
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.DeleteCourseUseCase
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

private const val TAG = "CourseDetailViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class CourseDetailViewModel(
    private val courseId: String,
    private val courseRepository: CourseRepository,
    private val taskRepository: TaskRepository,
    private val toggleTaskCompleted: ToggleTaskCompletedUseCase,
    private val deleteCourse: DeleteCourseUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)
    private val isDeleted = MutableStateFlow(false)

    val uiState: StateFlow<CourseDetailUiState> = retryTrigger
        .flatMapLatest {
            combine(
                courseRepository.observeCourse(courseId),
                taskRepository.observeTasks(),
                isDeleted,
            ) { course, tasks, deleted ->
                when {
                    deleted -> CourseDetailUiState.Deleted
                    course == null -> CourseDetailUiState.NotFound
                    else -> CourseDetailUiState.Success(
                        course = course,
                        progress = tasks.progressFor(courseId),
                        tasks = tasks
                            .filter { it.courseId == courseId }
                            .sortedForList(),
                    )
                }
            }
                .onStart { emit(CourseDetailUiState.Loading) }
                .catch { e ->
                    Log.e(TAG, "course $courseId failed", e)
                    emit(CourseDetailUiState.Error(e.toTasksMessageRes()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CourseDetailUiState.Loading)

    fun onRetry() {
        retryTrigger.value++
    }

    fun onToggleCompleted(task: Task) = toggleTaskCompleted(task)

    fun onDelete() {
        deleteCourse(courseId)
        isDeleted.value = true
    }
}

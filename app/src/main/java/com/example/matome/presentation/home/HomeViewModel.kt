package com.example.matome.presentation.home

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.daysLeft
import com.example.matome.domain.model.progressFor
import com.example.matome.domain.model.todayDate
import com.example.matome.domain.repository.AuthRepository
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.SettingsRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.GetActivityUseCase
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

private const val TAG = "HomeViewModel"
private const val WEEK_DAYS = 7

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val getActivity: GetActivityUseCase,
    private val toggleTaskCompleted: ToggleTaskCompletedUseCase,
) : ViewModel() {

    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<HomeUiState> = retryTrigger
        .flatMapLatest {
            combine(
                taskRepository.observeTasks(),
                courseRepository.observeCourses(),
                settingsRepository.settings,
            ) { tasks, courses, settings ->
                val today = todayDate()
                val openTasks = tasks.filter { !it.isCompleted }
                HomeUiState.Success(
                    userName = authRepository.currentUserName.orEmpty(),
                    showActivity = settings.showActivity,
                    activity = getActivity(tasks, today),
                    courses = courses.map { CourseItem(it, tasks.progressFor(it.id)) },
                    todayTasks = openTasks.filter { (it.daysLeft(today) ?: 1) <= 0 }.sortedByDueDate(),
                    weekTasks = openTasks.filter { (it.daysLeft(today) ?: 0) in 1..WEEK_DAYS }.sortedByDueDate(),
                ) as HomeUiState
            }
                .onStart { emit(HomeUiState.Loading) }
                .catch { e ->
                    Log.e(TAG, "home data failed", e)
                    emit(HomeUiState.Error(e.toTasksMessageRes()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState.Loading)

    fun onRetry() {
        retryTrigger.value++
    }

    fun onToggleCompleted(task: Task) = toggleTaskCompleted(task)

    private fun List<Task>.sortedByDueDate() = sortedBy { it.dueDate }
}

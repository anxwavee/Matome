package com.example.matome.presentation.tasks

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.AnalyticsRepository
import com.example.matome.domain.repository.TaskRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "TasksViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val repository: TaskRepository,
    private val analytics: AnalyticsRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(TaskFilter.All)
    private val courses = MutableStateFlow<List<Course>>(emptyList())
    private val retryTrigger = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            courses.value = runCatching { repository.getCourses() }.getOrDefault(emptyList())
        }
    }

    val uiState: StateFlow<TasksUiState> = retryTrigger
        .flatMapLatest {
            combine(repository.observeTasks(), courses, query, filter) { tasks, courses, query, filter ->
                TasksUiState.Success(
                    tasks = applyFilters(tasks, query, filter),
                    courses = courses,
                    searchQuery = query,
                    selectedFilter = filter,
                ) as TasksUiState
            }
                .onStart { emit(TasksUiState.Loading) }
                .catch { e ->
                    Log.e(TAG, "tasks flow failed", e)
                    emit(TasksUiState.Error(e.toTasksMessageRes()))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState.Loading)

    fun onSearchChange(newQuery: String) {
        query.value = newQuery
    }

    fun onFilterSelected(newFilter: TaskFilter) {
        filter.value = newFilter
    }

    fun onRetry() {
        retryTrigger.value++
    }

    fun onAddTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            try {
                repository.addTask(trimmed, courses.value.firstOrNull()?.id ?: 0)
                analytics.logTaskCreated(trimmed)
            } catch (e: Exception) {
                Log.e(TAG, "add failed", e)
            }
        }
    }

    fun onToggleCompleted(task: Task) {
        val nowCompleted = !task.isCompleted
        viewModelScope.launch {
            try {
                repository.setCompleted(task.id, nowCompleted)
                if (nowCompleted) analytics.logTaskCompleted(task.isUrgent)
            } catch (e: Exception) {
                Log.e(TAG, "toggle failed", e)
            }
        }
    }

    fun onDeleteTask(id: String) {
        viewModelScope.launch {
            try {
                repository.deleteTask(id)
            } catch (e: Exception) {
                Log.e(TAG, "delete failed", e)
            }
        }
    }

    private fun applyFilters(tasks: List<Task>, query: String, filter: TaskFilter): List<Task> {
        val byFilter = when (filter) {
            TaskFilter.All -> tasks
            TaskFilter.Urgent -> tasks.filter { it.isUrgent && !it.isCompleted }
            TaskFilter.Today -> tasks.filter { it.isDueToday && !it.isCompleted }
            TaskFilter.Done -> tasks.filter { it.isCompleted }
        }
        if (query.isBlank()) return byFilter
        return byFilter.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.description.contains(query, ignoreCase = true)
        }
    }
}

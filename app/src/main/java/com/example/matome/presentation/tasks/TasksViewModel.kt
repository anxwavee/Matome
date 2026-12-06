package com.example.matome.presentation.tasks

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.TaskFilter
import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.TaskRepository
import com.example.matome.domain.usecase.FilterTasksUseCase
import com.example.matome.domain.usecase.ToggleTaskCompletedUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "TasksViewModel"

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModel(
    private val taskRepository: TaskRepository,
    private val courseRepository: CourseRepository,
    private val filterTasks: FilterTasksUseCase,
    private val toggleTaskCompleted: ToggleTaskCompletedUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val filter = MutableStateFlow(TaskFilter.All)
    private val retryTrigger = MutableStateFlow(0)

    private val _events = Channel<TasksEvent>(Channel.BUFFERED)
    val events: Flow<TasksEvent> = _events.receiveAsFlow()

    val uiState: StateFlow<TasksUiState> = retryTrigger
        .flatMapLatest {
            combine(
                taskRepository.observeTasks(),
                courseRepository.observeCourses(),
                query,
                filter,
            ) { tasks, courses, query, filter ->
                TasksUiState.Success(
                    tasks = filterTasks(tasks, query, filter),
                    courses = courses,
                    searchQuery = query,
                    selectedFilter = filter,
                    hasAnyTasks = tasks.isNotEmpty(),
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

    fun onToggleCompleted(task: Task) = toggleTaskCompleted(task)

    fun onDeleteTask(task: Task) {
        taskRepository.deleteTask(task.id)
        viewModelScope.launch {
            _events.send(TasksEvent.TaskDeleted(task))
        }
    }

    fun onUndoDelete(task: Task) = taskRepository.restoreTask(task)
}

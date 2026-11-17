// P
package com.example.matome.presentation.tasks

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matome.data.remote.RetrofitClient
import com.example.matome.data.repository.TaskRepositoryImpl
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class TasksViewModel(
    private val repository: TaskRepository = TaskRepositoryImpl(RetrofitClient.api),
) : ViewModel() {

    private val _uiState = MutableStateFlow<TasksUiState>(TasksUiState.Loading)
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    private var allTasks: List<Task> = emptyList()
    private var courses: List<Course> = emptyList()
    private var query: String = ""
    private var filter: TaskFilter = TaskFilter.All

    init {
        Log.d("TasksViewModel", "init")
        loadTasks()
    }

    private fun loadTasks() {
        _uiState.value = TasksUiState.Loading
        viewModelScope.launch {
            try {
                courses = repository.getCourses()
                allTasks = repository.getTasks()
                showSuccess()
            } catch (e: IOException) {
                // R3
                Log.e("TasksViewModel", "load failed", e)
                _uiState.value = TasksUiState.Error("No connection. Check your internet and try again.")
            } catch (e: HttpException) {
                Log.e("TasksViewModel", "server error", e)
                _uiState.value = TasksUiState.Error("Server error: ${e.code()}")
            } catch (e: Exception) {
                Log.e("TasksViewModel", "unexpected error", e)
                _uiState.value = TasksUiState.Error(e.message ?: "Something went wrong")
            }
        }
    }

    private fun showSuccess() {
        _uiState.value = TasksUiState.Success(
            tasks = applyFilters(allTasks, query, filter),
            courses = courses,
            searchQuery = query,
            selectedFilter = filter,
        )
    }

    fun onSearchChange(newQuery: String) {
        query = newQuery
        showSuccess()
    }

    fun onFilterSelected(newFilter: TaskFilter) {
        filter = newFilter
        showSuccess()
    }

    fun onToggleCompleted(taskId: Int) {
        allTasks = allTasks.map {
            if (it.id == taskId) it.copy(isCompleted = !it.isCompleted) else it
        }
        showSuccess()
    }

    fun onRetry() {
        loadTasks()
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

    override fun onCleared() {
        Log.d("TasksViewModel", "onCleared")
        super.onCleared()
    }
}
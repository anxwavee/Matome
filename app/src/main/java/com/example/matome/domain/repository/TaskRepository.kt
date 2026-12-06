package com.example.matome.domain.repository

import com.example.matome.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    fun observeTask(id: String): Flow<Task?>
    suspend fun getTask(id: String): Task?
    fun addTask(task: Task)
    fun updateTask(task: Task)
    fun restoreTask(task: Task)
    fun setCompleted(id: String, completed: Boolean)
    fun deleteTask(id: String)
    fun removeCourseFromTasks(courseId: String)
}

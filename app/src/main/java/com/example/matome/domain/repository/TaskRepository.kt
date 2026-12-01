package com.example.matome.domain.repository

import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getCourses(): List<Course>
    suspend fun addTask(title: String, courseId: Int)
    suspend fun setCompleted(id: String, completed: Boolean)
    suspend fun deleteTask(id: String)
}

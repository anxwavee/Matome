package com.example.matome.domain.repository

import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task


// R4 interface
interface TaskRepository {
    suspend fun getTasks(): List<Task>
    suspend fun getCourses(): List<Course>
}
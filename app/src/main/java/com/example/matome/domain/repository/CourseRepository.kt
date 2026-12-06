package com.example.matome.domain.repository

import com.example.matome.domain.model.Course
import kotlinx.coroutines.flow.Flow

interface CourseRepository {
    fun observeCourses(): Flow<List<Course>>
    fun observeCourse(id: String): Flow<Course?>
    suspend fun getCourse(id: String): Course?
    fun addCourse(course: Course)
    fun updateCourse(course: Course)
    fun deleteCourse(id: String)

    fun observeCatalog(): Flow<List<Course>>
    suspend fun refreshCatalog(): Boolean
}

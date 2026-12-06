package com.example.matome.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Query("SELECT * FROM courses ORDER BY id")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM courses WHERE id = :id")
    fun observeCourse(id: Int): Flow<CourseEntity?>

    @Upsert
    suspend fun upsertAll(courses: List<CourseEntity>)
}

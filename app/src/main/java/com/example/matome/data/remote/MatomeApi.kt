package com.example.matome.data.remote

import com.example.matome.data.remote.dto.CourseDto
import com.example.matome.data.remote.dto.TaskDto
import retrofit2.http.GET

interface MatomeApi {
    @GET("tasks")
    suspend fun getTasks(): List<TaskDto>

    @GET("courses")
    suspend fun getCourses(): List<CourseDto>
}
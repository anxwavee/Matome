package com.example.matome.data.remote

import com.example.matome.data.remote.dto.CourseDto
import retrofit2.http.GET

interface MatomeApi {
    @GET("courses.json")
    suspend fun getCourses(): List<CourseDto>
}

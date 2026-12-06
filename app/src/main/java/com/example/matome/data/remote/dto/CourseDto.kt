package com.example.matome.data.remote.dto

data class CourseDto(
    val id: Int,
    val name: String,
    val teacher: String,
    val room: String,
    val progress: Double,
    val color: String,
    val cover: String,
)

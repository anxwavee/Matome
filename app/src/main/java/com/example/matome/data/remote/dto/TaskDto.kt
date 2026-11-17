package com.example.matome.data.remote.dto

data class TaskDto(
    val id: Int,
    val courseId: Int,
    val title: String,
    val description: String,
    val deadline: String,
    val timeLeft: String,
    val isUrgent: Boolean,
    val isDueToday: Boolean,
    val isCompleted: Boolean = false,
)

data class CourseDto(
    val id: Int,
    val name: String,
    val teacher: String,
    val room: String,
    val progress: Double,
    val color: String,
    val cover: String,
)
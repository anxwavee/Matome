// M

package com.example.matome.domain.model


enum class CourseColor { Blue, Green, Yellow }

data class Course(
    val id: Int,
    val name: String,
    val teacher: String,
    val room: String,
    val progress: Float,
    val color: CourseColor,
    val coverRes: Int,
)

data class Task(
    val id: String,
    val courseId: Int,
    val title: String,
    val description: String,
    val deadline: String,
    val timeLeft: String,
    val isUrgent: Boolean,
    val isDueToday: Boolean,
    val isCompleted: Boolean = false,
)
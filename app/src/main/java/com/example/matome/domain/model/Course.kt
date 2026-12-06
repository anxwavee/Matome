package com.example.matome.domain.model

enum class CourseColor { Blue, Green, Yellow }

data class Course(
    val id: String = "",
    val name: String,
    val teacher: String = "",
    val room: String = "",
    val color: CourseColor = CourseColor.Blue,
    val cover: String = "",
)

fun List<Task>.progressFor(courseId: String): Float {
    val courseTasks = filter { it.courseId == courseId }
    if (courseTasks.isEmpty()) return 0f
    return courseTasks.count { it.isCompleted }.toFloat() / courseTasks.size
}

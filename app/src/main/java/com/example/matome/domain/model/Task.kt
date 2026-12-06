package com.example.matome.domain.model

data class Task(
    val id: String = "",
    val courseId: String? = null,
    val title: String,
    val description: String = "",
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
)

enum class TaskFilter { All, Urgent, Today, Done }

// open tasks first, then by deadline (tasks without a deadline go last)
fun List<Task>.sortedForList(): List<Task> =
    sortedWith(compareBy<Task> { it.isCompleted }.thenBy { it.dueDate ?: Long.MAX_VALUE })

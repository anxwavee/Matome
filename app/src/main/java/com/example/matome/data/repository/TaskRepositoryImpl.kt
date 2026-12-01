// D
package com.example.matome.data.repository

import com.example.matome.R
import com.example.matome.data.remote.MatomeApi
import com.example.matome.data.remote.dto.CourseDto
import com.example.matome.data.remote.dto.TaskDto
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.model.Task
import com.example.matome.domain.repository.TaskRepository

// R4 task repository implementation
class TaskRepositoryImpl(
    private val api: MatomeApi,
) : TaskRepository {
// R1
    override suspend fun getTasks(): List<Task> =
        api.getTasks().map { it.toDomain() }

    override suspend fun getCourses(): List<Course> =
        api.getCourses().map { it.toDomain() }
    // end of r1
}

private fun TaskDto.toDomain() = Task(
    id = id, courseId = courseId, title = title, description = description,
    deadline = deadline, timeLeft = timeLeft, isUrgent = isUrgent,
    isDueToday = isDueToday, isCompleted = isCompleted,
)

private fun CourseDto.toDomain() = Course(
    id = id, name = name, teacher = teacher, room = room,
    progress = progress.toFloat(),
    color = CourseColor.valueOf(color),
    coverRes = when (cover) {
        "cover_android" -> R.drawable.cover_android
        "cover_ml" -> R.drawable.cover_ml
        "cover_algorithms" -> R.drawable.cover_algorithms
        else -> R.drawable.cover_databases
    },
)
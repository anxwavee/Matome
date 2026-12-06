package com.example.matome.domain.usecase

import com.example.matome.domain.repository.CourseRepository
import com.example.matome.domain.repository.TaskRepository

// Deletes the course but keeps its tasks: they just stop belonging to a course
class DeleteCourseUseCase(
    private val courseRepository: CourseRepository,
    private val taskRepository: TaskRepository,
) {

    operator fun invoke(courseId: String) {
        taskRepository.removeCourseFromTasks(courseId)
        courseRepository.deleteCourse(courseId)
    }
}

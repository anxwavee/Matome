package com.example.matome.domain.usecase

import com.example.matome.domain.model.Course
import com.example.matome.domain.repository.CourseRepository

class SaveCourseUseCase(private val repository: CourseRepository) {

    operator fun invoke(course: Course) {
        val cleanCourse = course.copy(
            name = course.name.trim(),
            teacher = course.teacher.trim(),
            room = course.room.trim(),
        )
        if (cleanCourse.id.isEmpty()) {
            repository.addCourse(cleanCourse)
        } else {
            repository.updateCourse(cleanCourse)
        }
    }
}

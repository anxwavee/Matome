package com.example.matome.data.mapper

import com.example.matome.data.local.CourseEntity
import com.example.matome.data.remote.dto.CourseDocument
import com.example.matome.data.remote.dto.CourseDto
import com.example.matome.data.remote.dto.TaskDocument
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.model.Task

private fun courseColorOf(name: String) = CourseColor.entries.find { it.name == name } ?: CourseColor.Blue

fun CourseDto.toEntity() = CourseEntity(
    id = id,
    name = name,
    teacher = teacher,
    room = room,
    progress = progress.toFloat(),
    color = color,
    cover = cover,
)

// catalog courses are only templates, so they get an id that never matches a real course
fun CourseEntity.toDomain() = Course(
    id = "catalog_$id",
    name = name,
    teacher = teacher,
    room = room,
    color = courseColorOf(color),
    cover = cover,
)

fun CourseDocument.toDomain() = Course(
    id = id,
    name = name,
    teacher = teacher,
    room = room,
    color = courseColorOf(color),
    cover = cover,
)

fun Course.toDocument() = CourseDocument(
    name = name,
    teacher = teacher,
    room = room,
    color = color.name,
    cover = cover,
)

fun TaskDocument.toDomain() = Task(
    id = id,
    courseId = courseRef,
    title = title,
    description = description,
    dueDate = dueDate,
    isCompleted = completed,
    completedAt = completedAt,
)

fun Task.toDocument() = TaskDocument(
    courseRef = courseId,
    title = title,
    description = description,
    dueDate = dueDate,
    completed = isCompleted,
    completedAt = completedAt,
)

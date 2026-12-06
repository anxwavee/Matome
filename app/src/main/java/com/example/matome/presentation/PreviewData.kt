package com.example.matome.presentation

import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.model.DAY_MILLIS
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.todayDate

// Fake data for @Preview functions only
object PreviewData {

    val courses = listOf(
        Course("1", "Android Development", "M. Taskynbayeva", "Room 402", CourseColor.Blue, "cover_android"),
        Course("2", "Machine Learning", "D. Nurlanova", "Room 215", CourseColor.Green, "cover_ml"),
        Course("3", "Algorithms and Data Structures", "M. Omarov", "Room 118", CourseColor.Yellow, "cover_algorithms"),
    )

    val tasks = listOf(
        Task(
            id = "1",
            courseId = "2",
            title = "Finish linear regression notebook",
            description = "Complete the last two exercises and plot the loss curve.",
            dueDate = todayDate(),
        ),
        Task(
            id = "2",
            courseId = "1",
            title = "Prepare the final project demo",
            description = "Record the video and update the README.",
            dueDate = todayDate() + 4 * DAY_MILLIS,
        ),
        Task(
            id = "3",
            courseId = "3",
            title = "Read chapter 5",
            isCompleted = true,
            completedAt = System.currentTimeMillis(),
        ),
    )

    val activity = List(84) { if (it % 3 == 0) 0 else it % 5 }
}

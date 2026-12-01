package com.example.matome.data

import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.domain.model.Task
import kotlin.random.Random

object SampleData {

    const val USER_NAME = "Student"

    val courses = listOf(
        Course(
            id = 1,
            name = "Android Development",
            teacher = "M. Taskynbayeva",
            room = "Room 402",
            progress = 0.6f,
            color = CourseColor.Blue,
            coverRes = R.drawable.cover_android,
        ),
        Course(
            id = 2,
            name = "Machine Learning",
            teacher = "D. Nurlanova",
            room = "Room 215",
            progress = 0.3f,
            color = CourseColor.Green,
            coverRes = R.drawable.cover_ml,
        ),
        Course(
            id = 3,
            name = "Algorithms and Data Structures",
            teacher = "M. Omarov",
            room = "Room 118",
            progress = 0.8f,
            color = CourseColor.Yellow,
            coverRes = R.drawable.cover_algorithms,
        ),
        // No tasks yet -> its course screen shows the empty state.
        Course(
            id = 4,
            name = "Databases",
            teacher = "K. Akhmetova",
            room = "Room 305",
            progress = 0.1f,
            color = CourseColor.Blue,
            coverRes = R.drawable.cover_databases,
        ),
    )

    val tasks = listOf(
        Task(
            "1", 2, "Finish linear regression notebook",
            "Complete the last two exercises and plot the loss curve.",
            deadline = "29.09", timeLeft = "3 h left", isUrgent = true, isDueToday = true
        ),
    )

    val activity: List<Int> = Random(seed = 2026).let { random ->
        List(84) { if (random.nextInt(10) < 3) 0 else random.nextInt(1, 5) }
    }
}

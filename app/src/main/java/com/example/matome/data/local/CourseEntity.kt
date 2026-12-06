package com.example.matome.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val teacher: String,
    val room: String,
    val progress: Float,
    val color: String,
    val cover: String,
)

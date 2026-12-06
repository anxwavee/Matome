package com.example.matome.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CourseEntity::class], version = 1, exportSchema = false)
abstract class MatomeDatabase : RoomDatabase() {
    abstract fun courseDao(): CourseDao
}

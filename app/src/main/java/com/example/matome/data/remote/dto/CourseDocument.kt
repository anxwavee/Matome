package com.example.matome.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class CourseDocument(
    @DocumentId val id: String = "",
    val name: String = "",
    val teacher: String = "",
    val room: String = "",
    val color: String = "",
    val cover: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

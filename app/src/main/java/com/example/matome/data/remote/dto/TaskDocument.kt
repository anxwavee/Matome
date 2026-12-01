package com.example.matome.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class TaskDocument(
    @DocumentId val id: String = "",
    val courseId: Int = 0,
    val title: String = "",
    val description: String = "",
    val deadline: String = "",
    val timeLeft: String = "",
    val urgent: Boolean = false,
    val dueToday: Boolean = false,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
)
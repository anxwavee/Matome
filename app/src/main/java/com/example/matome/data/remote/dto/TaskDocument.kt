package com.example.matome.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp

data class TaskDocument(
    @DocumentId val id: String = "",
    val courseRef: String? = null,
    val title: String = "",
    val description: String = "",
    val dueDate: Long? = null,
    val completed: Boolean = false,
    val completedAt: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

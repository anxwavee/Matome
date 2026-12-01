package com.example.matome.presentation.tasks

import androidx.annotation.StringRes
import com.example.matome.R
import com.google.firebase.firestore.FirebaseFirestoreException

@StringRes
fun Throwable.toTasksMessageRes(): Int = when {
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        R.string.tasks_error_permission
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
        R.string.tasks_error_network
    else -> R.string.tasks_error_generic
}

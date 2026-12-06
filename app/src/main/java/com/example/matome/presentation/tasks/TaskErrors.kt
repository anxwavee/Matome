package com.example.matome.presentation.tasks

import androidx.annotation.StringRes
import com.example.matome.R
import com.example.matome.domain.model.TaskFilter
import com.google.firebase.firestore.FirebaseFirestoreException

@StringRes
fun Throwable.toTasksMessageRes(): Int = when {
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.PERMISSION_DENIED ->
        R.string.tasks_error_permission
    this is FirebaseFirestoreException && code == FirebaseFirestoreException.Code.UNAVAILABLE ->
        R.string.error_network
    else -> R.string.error_generic
}

@StringRes
fun TaskFilter.labelRes(): Int = when (this) {
    TaskFilter.All -> R.string.filter_all
    TaskFilter.Urgent -> R.string.filter_urgent
    TaskFilter.Today -> R.string.filter_today
    TaskFilter.Done -> R.string.filter_done
}

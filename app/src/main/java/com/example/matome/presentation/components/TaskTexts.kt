package com.example.matome.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.example.matome.R
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.daysLeft
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

fun formatDate(dateMillis: Long): String {
    val format = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
    format.timeZone = TimeZone.getTimeZone("UTC")
    return format.format(Date(dateMillis))
}

@Composable
fun dueDateText(task: Task): String {
    val dueDate = task.dueDate ?: return stringResource(R.string.task_no_deadline)
    return stringResource(R.string.task_due, formatDate(dueDate))
}

@Composable
fun timeLeftText(task: Task): String {
    if (task.isCompleted) return stringResource(R.string.task_completed)
    val days = task.daysLeft() ?: return ""
    return when {
        days < 0 -> stringResource(R.string.task_overdue)
        days == 0 -> stringResource(R.string.task_due_today)
        days == 1 -> stringResource(R.string.task_due_tomorrow)
        else -> pluralStringResource(R.plurals.task_days_left, days, days)
    }
}

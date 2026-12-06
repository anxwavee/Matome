package com.example.matome.domain.model

import java.util.Calendar
import java.util.TimeZone

const val DAY_MILLIS = 24 * 60 * 60 * 1000L

// A date without time is stored as UTC midnight of that day (the same format the DatePicker returns)
fun toDateOnly(millis: Long): Long {
    val local = Calendar.getInstance()
    local.timeInMillis = millis
    val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
    return utc.timeInMillis
}

fun todayDate(): Long = toDateOnly(System.currentTimeMillis())

fun Task.daysLeft(today: Long = todayDate()): Int? =
    dueDate?.let { ((it - today) / DAY_MILLIS).toInt() }

fun Task.isUrgent(today: Long = todayDate()): Boolean {
    val days = daysLeft(today) ?: return false
    return !isCompleted && days <= 1
}

package com.example.matome.domain.usecase

import com.example.matome.domain.model.DAY_MILLIS
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.toDateOnly
import com.example.matome.domain.model.todayDate
import java.util.Calendar
import java.util.TimeZone

// Counts completed tasks per day for the activity grid. The grid starts on a Monday, 12 weeks ago.
class GetActivityUseCase {

    operator fun invoke(tasks: List<Task>, today: Long = todayDate()): List<Int> {
        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        calendar.timeInMillis = today
        val daysSinceMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        val start = today - (daysSinceMonday + (WEEKS - 1) * 7) * DAY_MILLIS

        val counts = MutableList(WEEKS * 7) { 0 }
        tasks.mapNotNull { it.completedAt }.forEach { completedAt ->
            val index = ((toDateOnly(completedAt) - start) / DAY_MILLIS).toInt()
            if (index in counts.indices) {
                counts[index]++
            }
        }
        return counts
    }

    companion object {
        const val WEEKS = 12
    }
}

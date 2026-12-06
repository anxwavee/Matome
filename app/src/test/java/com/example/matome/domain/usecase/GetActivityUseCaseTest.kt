package com.example.matome.domain.usecase

import com.example.matome.domain.model.Task
import com.example.matome.domain.model.toDateOnly
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class GetActivityUseCaseTest {

    private val getActivity = GetActivityUseCase()

    private fun millisOf(year: Int, month: Int, day: Int, hour: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.clear()
        calendar.set(year, month, day, hour, 0)
        return calendar.timeInMillis
    }

    @Test
    fun countsCompletedTasksOnTheRightDay() {
        // Sunday 6 Dec 2026, so the last column of the grid is this week
        val today = toDateOnly(millisOf(2026, Calendar.DECEMBER, 6, 12))
        val tasks = listOf(
            Task(title = "a", isCompleted = true, completedAt = millisOf(2026, Calendar.DECEMBER, 6, 9)),
            Task(title = "b", isCompleted = true, completedAt = millisOf(2026, Calendar.DECEMBER, 6, 18)),
            Task(title = "c", isCompleted = true, completedAt = millisOf(2026, Calendar.DECEMBER, 1, 10)),
            Task(title = "d"),
        )

        val counts = getActivity(tasks, today)

        assertEquals(84, counts.size)
        assertEquals(2, counts[83])
        assertEquals(1, counts[78])
        assertEquals(3, counts.sum())
    }
}

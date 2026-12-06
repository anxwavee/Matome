package com.example.matome.domain.usecase

import com.example.matome.domain.model.DAY_MILLIS
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.TaskFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterTasksUseCaseTest {

    private val filterTasks = FilterTasksUseCase()
    private val today = 20_000 * DAY_MILLIS

    private val tasks = listOf(
        Task(id = "1", title = "Linear regression", dueDate = today),
        Task(id = "2", title = "Read chapter 5", dueDate = today + 5 * DAY_MILLIS),
        Task(id = "3", title = "Old homework", dueDate = today - DAY_MILLIS, isCompleted = true),
        Task(id = "4", title = "Regression report", description = "no deadline"),
    )

    @Test
    fun allFilter_putsOpenTasksFirst_sortedByDeadline() {
        val result = filterTasks(tasks, "", TaskFilter.All, today)
        assertEquals(listOf("1", "2", "4", "3"), result.map { it.id })
    }

    @Test
    fun urgentFilter_keepsOpenTasksDueSoon() {
        val result = filterTasks(tasks, "", TaskFilter.Urgent, today)
        assertEquals(listOf("1"), result.map { it.id })
    }

    @Test
    fun doneFilter_keepsCompletedTasks() {
        val result = filterTasks(tasks, "", TaskFilter.Done, today)
        assertEquals(listOf("3"), result.map { it.id })
    }

    @Test
    fun search_ignoresCase() {
        val result = filterTasks(tasks, "  REGRESSION ", TaskFilter.All, today)
        assertEquals(listOf("1", "4"), result.map { it.id })
    }
}

package com.example.matome.presentation.home

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.ActivityHeatmap
import com.example.matome.presentation.components.CourseCard
import com.example.matome.presentation.components.EmptyState
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeBottomBar
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.SectionHeader
import com.example.matome.presentation.components.TaskCard
import com.example.matome.presentation.navigation.Routes
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeRoute(
    onTaskClick: (taskId: String) -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    onSeeAllClick: () -> Unit,
    onAddTask: () -> Unit,
    onAddCourse: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onTaskClick = onTaskClick,
        onToggleCompleted = viewModel::onToggleCompleted,
        onCourseClick = onCourseClick,
        onSeeAllClick = onSeeAllClick,
        onAddTask = onAddTask,
        onAddCourse = onAddCourse,
        onRetry = viewModel::onRetry,
        onBottomNavClick = onBottomNavClick,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onTaskClick: (taskId: String) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    onSeeAllClick: () -> Unit,
    onAddTask: () -> Unit,
    onAddCourse: () -> Unit,
    onRetry: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = if (uiState is HomeUiState.Success && uiState.userName.isNotEmpty()) {
        stringResource(R.string.home_title, uiState.userName)
    } else {
        stringResource(R.string.app_name)
    }

    Scaffold(
        modifier = modifier,
        topBar = { MatomeTopBar(title = title) },
        bottomBar = { MatomeBottomBar(currentRoute = Routes.HOME, onItemClick = onBottomNavClick) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.task_add))
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            is HomeUiState.Loading -> LoadingState(modifier = contentModifier)
            is HomeUiState.Error -> ErrorState(
                messageRes = uiState.messageRes,
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is HomeUiState.Success -> HomeContent(
                state = uiState,
                onTaskClick = onTaskClick,
                onToggleCompleted = onToggleCompleted,
                onCourseClick = onCourseClick,
                onSeeAllClick = onSeeAllClick,
                onAddCourse = onAddCourse,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun HomeContent(
    state: HomeUiState.Success,
    onTaskClick: (taskId: String) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    onSeeAllClick: () -> Unit,
    onAddCourse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val courses = state.courses.map { it.course }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.m, top = Spacing.m, end = Spacing.m, bottom = Spacing.fabClearance),
        verticalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        if (state.showActivity) {
            item { SectionHeader(title = stringResource(R.string.home_activity)) }
            item { ActivityHeatmap(dailyCounts = state.activity) }
        }

        item {
            SectionHeader(
                title = stringResource(R.string.home_courses),
                actionLabel = stringResource(R.string.course_add),
                onActionClick = onAddCourse,
            )
        }
        item {
            if (state.courses.isEmpty()) {
                EmptyState(
                    title = stringResource(R.string.courses_empty_title),
                    message = stringResource(R.string.courses_empty_message),
                )
            } else {
                CourseRow(courses = state.courses, onCourseClick = onCourseClick)
            }
        }

        item {
            SectionHeader(
                title = stringResource(R.string.home_today),
                actionLabel = stringResource(R.string.home_see_all),
                onActionClick = onSeeAllClick,
            )
        }
        taskSection(
            tasks = state.todayTasks,
            courses = courses,
            emptyTitle = R.string.home_today_empty_title,
            emptyMessage = R.string.home_today_empty_message,
            onTaskClick = onTaskClick,
            onToggleCompleted = onToggleCompleted,
        )

        item { SectionHeader(title = stringResource(R.string.home_this_week)) }
        taskSection(
            tasks = state.weekTasks,
            courses = courses,
            emptyTitle = R.string.home_week_empty_title,
            emptyMessage = R.string.home_week_empty_message,
            onTaskClick = onTaskClick,
            onToggleCompleted = onToggleCompleted,
        )
    }
}

@Composable
private fun CourseRow(courses: List<CourseItem>, onCourseClick: (courseId: String) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        items(courses, key = { it.course.id }) { item ->
            CourseCard(
                course = item.course,
                progress = item.progress,
                onClick = { onCourseClick(item.course.id) },
            )
        }
    }
}

private fun LazyListScope.taskSection(
    tasks: List<Task>,
    courses: List<Course>,
    @StringRes emptyTitle: Int,
    @StringRes emptyMessage: Int,
    onTaskClick: (taskId: String) -> Unit,
    onToggleCompleted: (Task) -> Unit,
) {
    if (tasks.isEmpty()) {
        item {
            EmptyState(title = stringResource(emptyTitle), message = stringResource(emptyMessage))
        }
    } else {
        items(tasks, key = { it.id }) { task ->
            TaskCard(
                task = task,
                course = courses.find { it.id == task.courseId },
                onClick = { onTaskClick(task.id) },
                onToggleCompleted = { onToggleCompleted(task) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenPreview() {
    MatomeTheme {
        HomeScreen(
            uiState = HomeUiState.Success(
                userName = "Anel",
                showActivity = true,
                activity = PreviewData.activity,
                courses = PreviewData.courses.map { CourseItem(it, 0.5f) },
                todayTasks = PreviewData.tasks.take(1),
                weekTasks = PreviewData.tasks.drop(1).take(1),
            ),
            onTaskClick = {}, onToggleCompleted = {}, onCourseClick = {}, onSeeAllClick = {},
            onAddTask = {}, onAddCourse = {}, onRetry = {}, onBottomNavClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HomeScreenErrorPreview() {
    MatomeTheme {
        HomeScreen(
            uiState = HomeUiState.Error(R.string.error_network),
            onTaskClick = {}, onToggleCompleted = {}, onCourseClick = {}, onSeeAllClick = {},
            onAddTask = {}, onAddCourse = {}, onRetry = {}, onBottomNavClick = {},
        )
    }
}

package com.example.matome.presentation.course

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.Task
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.ConfirmDeleteDialog
import com.example.matome.presentation.components.CourseCover
import com.example.matome.presentation.components.EmptyState
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.InfoRow
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.SectionHeader
import com.example.matome.presentation.components.TaskCard
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.roundToInt

private val CoverHeight = 140.dp

@Composable
fun CourseDetailRoute(
    courseId: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onTaskClick: (taskId: String) -> Unit,
    viewModel: CourseDetailViewModel = koinViewModel(parameters = { parametersOf(courseId) }),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is CourseDetailUiState.Deleted) onBackClick()
    }

    CourseDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onDelete = viewModel::onDelete,
        onTaskClick = onTaskClick,
        onToggleCompleted = viewModel::onToggleCompleted,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun CourseDetailScreen(
    uiState: CourseDetailUiState,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDelete: () -> Unit,
    onTaskClick: (taskId: String) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    val title = if (uiState is CourseDetailUiState.Success) {
        uiState.course.name
    } else {
        stringResource(R.string.course_title)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            MatomeTopBar(
                title = title,
                onBackClick = onBackClick,
                actions = {
                    if (uiState is CourseDetailUiState.Success) {
                        IconButton(onClick = onEditClick) {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = stringResource(R.string.course_edit))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = stringResource(R.string.course_delete))
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            is CourseDetailUiState.Loading, is CourseDetailUiState.Deleted -> LoadingState(modifier = contentModifier)
            is CourseDetailUiState.NotFound -> EmptyState(
                title = stringResource(R.string.course_not_found_title),
                message = stringResource(R.string.course_not_found_message),
                modifier = contentModifier,
            )
            is CourseDetailUiState.Error -> ErrorState(
                messageRes = uiState.messageRes,
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is CourseDetailUiState.Success -> CourseDetailContent(
                state = uiState,
                onTaskClick = onTaskClick,
                onToggleCompleted = onToggleCompleted,
                modifier = contentModifier,
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.course_delete_dialog_title),
            message = stringResource(R.string.course_delete_dialog_message),
            onConfirm = onDelete,
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun CourseDetailContent(
    state: CourseDetailUiState.Success,
    onTaskClick: (taskId: String) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    modifier: Modifier = Modifier,
) {
    val course = state.course

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        item {
            CourseCover(
                course = course,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CoverHeight)
                    .clip(MaterialTheme.shapes.large),
            )
        }
        if (course.teacher.isNotBlank()) {
            item { InfoRow(icon = Icons.Filled.Person, label = stringResource(R.string.course_teacher), value = course.teacher) }
        }
        if (course.room.isNotBlank()) {
            item { InfoRow(icon = Icons.Filled.LocationOn, label = stringResource(R.string.course_room), value = course.room) }
        }
        item {
            InfoRow(
                icon = Icons.Filled.CheckCircle,
                label = stringResource(R.string.course_progress),
                value = stringResource(R.string.percent, (state.progress * 100).roundToInt()),
            )
        }
        item { SectionHeader(title = stringResource(R.string.course_tasks)) }
        if (state.tasks.isEmpty()) {
            item {
                EmptyState(
                    title = stringResource(R.string.course_no_tasks_title),
                    message = stringResource(R.string.course_no_tasks_message),
                )
            }
        } else {
            items(state.tasks, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    course = course,
                    onClick = { onTaskClick(task.id) },
                    onToggleCompleted = { onToggleCompleted(task) },
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun CourseDetailScreenPreview() {
    MatomeTheme {
        CourseDetailScreen(
            uiState = CourseDetailUiState.Success(
                course = PreviewData.courses[0],
                progress = 0.5f,
                tasks = PreviewData.tasks.filter { it.courseId == "1" },
            ),
            onBackClick = {}, onEditClick = {}, onDelete = {}, onTaskClick = {}, onToggleCompleted = {}, onRetry = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun CourseDetailEmptyPreview() {
    MatomeTheme {
        CourseDetailScreen(
            uiState = CourseDetailUiState.Success(course = PreviewData.courses[2], progress = 0f, tasks = emptyList()),
            onBackClick = {}, onEditClick = {}, onDelete = {}, onTaskClick = {}, onToggleCompleted = {}, onRetry = {},
        )
    }
}

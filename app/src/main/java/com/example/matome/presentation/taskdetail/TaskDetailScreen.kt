package com.example.matome.presentation.taskdetail

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.isUrgent
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.ConfirmDeleteDialog
import com.example.matome.presentation.components.CourseCover
import com.example.matome.presentation.components.EmptyState
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.InfoRow
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.dueDateText
import com.example.matome.presentation.components.timeLeftText
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import com.example.matome.presentation.theme.accent
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private val CoverHeight = 120.dp

@Composable
fun TaskDetailRoute(
    taskId: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    viewModel: TaskDetailViewModel = koinViewModel(parameters = { parametersOf(taskId) }),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is TaskDetailUiState.Deleted) onBackClick()
    }

    TaskDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onEditClick = onEditClick,
        onDelete = viewModel::onDelete,
        onToggleCompleted = viewModel::onToggleCompleted,
        onCourseClick = onCourseClick,
        onRetry = viewModel::onRetry,
    )
}

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDelete: () -> Unit,
    onToggleCompleted: () -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            MatomeTopBar(
                title = stringResource(R.string.task_detail_title),
                onBackClick = onBackClick,
                actions = {
                    if (uiState is TaskDetailUiState.Success) {
                        IconButton(onClick = onEditClick) {
                            Icon(imageVector = Icons.Filled.Edit, contentDescription = stringResource(R.string.task_edit))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = stringResource(R.string.task_delete))
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            is TaskDetailUiState.Loading, is TaskDetailUiState.Deleted -> LoadingState(modifier = contentModifier)
            is TaskDetailUiState.NotFound -> EmptyState(
                title = stringResource(R.string.task_not_found_title),
                message = stringResource(R.string.task_not_found_message),
                modifier = contentModifier,
            )
            is TaskDetailUiState.Error -> ErrorState(
                messageRes = uiState.messageRes,
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is TaskDetailUiState.Success -> TaskDetailContent(
                task = uiState.task,
                course = uiState.course,
                onToggleCompleted = onToggleCompleted,
                onCourseClick = onCourseClick,
                modifier = contentModifier,
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            title = stringResource(R.string.task_delete_dialog_title),
            message = stringResource(R.string.task_delete_dialog_message),
            onConfirm = onDelete,
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun TaskDetailContent(
    task: Task,
    course: Course?,
    onToggleCompleted: () -> Unit,
    onCourseClick: (courseId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.m)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        if (course != null) {
            CourseCover(
                course = course,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(CoverHeight)
                    .clip(MaterialTheme.shapes.large),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text = course?.name ?: stringResource(R.string.task_no_course),
                style = MaterialTheme.typography.labelLarge,
                color = course?.color?.accent() ?: MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(text = task.title, style = MaterialTheme.typography.headlineSmall)
            if (task.isUrgent()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Text(
                        text = stringResource(R.string.task_urgent),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        Text(
            text = task.description.ifBlank { stringResource(R.string.task_no_description) },
            style = MaterialTheme.typography.bodyLarge,
            color = if (task.description.isBlank()) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
        )

        InfoRow(icon = Icons.Filled.DateRange, label = stringResource(R.string.task_deadline), value = dueDateText(task))
        val timeLeft = timeLeftText(task)
        if (timeLeft.isNotEmpty()) {
            InfoRow(icon = Icons.Filled.Info, label = stringResource(R.string.task_status), value = timeLeft)
        }
        if (course != null) {
            InfoRow(icon = Icons.Filled.Person, label = stringResource(R.string.course_teacher), value = course.teacher)
            InfoRow(icon = Icons.Filled.LocationOn, label = stringResource(R.string.course_room), value = course.room)
        }

        Button(onClick = onToggleCompleted, modifier = Modifier.fillMaxWidth()) {
            if (!task.isCompleted) {
                Icon(imageVector = Icons.Filled.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(Spacing.s))
            }
            Text(stringResource(if (task.isCompleted) R.string.task_mark_not_done else R.string.task_mark_done))
        }
        if (course != null) {
            OutlinedButton(onClick = { onCourseClick(course.id) }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.task_open_course, course.name),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun TaskDetailScreenPreview() {
    MatomeTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState.Success(PreviewData.tasks[0], PreviewData.courses[1]),
            onBackClick = {}, onEditClick = {}, onDelete = {}, onToggleCompleted = {},
            onCourseClick = {}, onRetry = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TaskDetailNotFoundPreview() {
    MatomeTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState.NotFound,
            onBackClick = {}, onEditClick = {}, onDelete = {}, onToggleCompleted = {},
            onCourseClick = {}, onRetry = {},
        )
    }
}

package com.example.matome.presentation.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.TaskFilter
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.EmptyState
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeBottomBar
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.TaskCard
import com.example.matome.presentation.navigation.Routes
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasksRoute(
    onTaskClick: (taskId: String) -> Unit,
    onAddTask: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    viewModel: TasksViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.task_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is TasksEvent.TaskDeleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedMessage,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onUndoDelete(event.task)
                    }
                }
            }
        }
    }

    TasksScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSearchChange = viewModel::onSearchChange,
        onFilterSelected = viewModel::onFilterSelected,
        onToggleCompleted = viewModel::onToggleCompleted,
        onDeleteTask = viewModel::onDeleteTask,
        onRetry = viewModel::onRetry,
        onTaskClick = onTaskClick,
        onAddTask = onAddTask,
        onBottomNavClick = onBottomNavClick,
    )
}

@Composable
fun TasksScreen(
    uiState: TasksUiState,
    snackbarHostState: SnackbarHostState,
    onSearchChange: (String) -> Unit,
    onFilterSelected: (TaskFilter) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onRetry: () -> Unit,
    onTaskClick: (taskId: String) -> Unit,
    onAddTask: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { MatomeTopBar(title = stringResource(R.string.tasks_title)) },
        bottomBar = { MatomeBottomBar(currentRoute = Routes.TASKS, onItemClick = onBottomNavClick) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddTask) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = stringResource(R.string.task_add))
            }
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            is TasksUiState.Loading -> LoadingState(modifier = contentModifier)
            is TasksUiState.Error -> ErrorState(
                messageRes = uiState.messageRes,
                onRetry = onRetry,
                modifier = contentModifier,
            )
            is TasksUiState.Success -> TasksContent(
                state = uiState,
                onSearchChange = onSearchChange,
                onFilterSelected = onFilterSelected,
                onToggleCompleted = onToggleCompleted,
                onDeleteTask = onDeleteTask,
                onTaskClick = onTaskClick,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun TasksContent(
    state: TasksUiState.Success,
    onSearchChange: (String) -> Unit,
    onFilterSelected: (TaskFilter) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onTaskClick: (taskId: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = onSearchChange,
            label = { Text(stringResource(R.string.tasks_search)) },
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.m),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.m, vertical = Spacing.s),
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            items(TaskFilter.entries, key = { it.name }) { filter ->
                FilterChip(
                    selected = filter == state.selectedFilter,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(stringResource(filter.labelRes())) },
                )
            }
        }

        when {
            !state.hasAnyTasks -> EmptyState(
                title = stringResource(R.string.tasks_empty_title),
                message = stringResource(R.string.tasks_empty_message),
            )
            state.tasks.isEmpty() -> EmptyState(
                title = stringResource(R.string.tasks_no_match_title),
                message = stringResource(R.string.tasks_no_match_message),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = Spacing.m, end = Spacing.m, bottom = Spacing.fabClearance),
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                items(state.tasks, key = { it.id }) { task ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.animateItem(),
                    ) {
                        TaskCard(
                            task = task,
                            course = state.courses.find { it.id == task.courseId },
                            onClick = { onTaskClick(task.id) },
                            onToggleCompleted = { onToggleCompleted(task) },
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = { onDeleteTask(task) }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = stringResource(R.string.task_delete),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TasksPreview(state: TasksUiState) {
    MatomeTheme {
        TasksScreen(
            uiState = state,
            snackbarHostState = remember { SnackbarHostState() },
            onSearchChange = {}, onFilterSelected = {}, onToggleCompleted = {}, onDeleteTask = {},
            onRetry = {}, onTaskClick = {}, onAddTask = {}, onBottomNavClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TasksContentPreview() = TasksPreview(
    TasksUiState.Success(
        tasks = PreviewData.tasks,
        courses = PreviewData.courses,
        searchQuery = "",
        selectedFilter = TaskFilter.All,
        hasAnyTasks = true,
    )
)

@PreviewLightDark
@Composable
private fun TasksEmptyPreview() = TasksPreview(
    TasksUiState.Success(
        tasks = emptyList(),
        courses = PreviewData.courses,
        searchQuery = "xyz",
        selectedFilter = TaskFilter.All,
        hasAnyTasks = true,
    )
)

@PreviewLightDark
@Composable
private fun TasksErrorPreview() = TasksPreview(TasksUiState.Error(R.string.error_network))

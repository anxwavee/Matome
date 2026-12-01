package com.example.matome.presentation.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.res.stringResource
import com.example.matome.R
import com.example.matome.domain.model.Task
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import com.example.matome.data.SampleData
import com.example.matome.navigation.Routes
import com.example.matome.ui.components.EmptyState
import com.example.matome.ui.components.MatomeBottomBar
import com.example.matome.ui.components.MatomeTopBar
import com.example.matome.ui.components.TaskCard
import com.example.matome.ui.theme.MatomeTheme
import com.example.matome.ui.theme.Spacing

@Composable
fun TasksRoute(
    onTaskClick: (taskId: String) -> Unit,
    onBackClick: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    viewModel: TasksViewModel = koinViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TasksScreen(
        uiState = uiState,
        onSearchChange = viewModel::onSearchChange,
        onFilterSelected = viewModel::onFilterSelected,
        onToggleCompleted = viewModel::onToggleCompleted,
        onAddTask = viewModel::onAddTask,
        onDeleteTask = viewModel::onDeleteTask,
        onRetry = viewModel::onRetry,
        onTaskClick = onTaskClick,
        onBackClick = onBackClick,
        onBottomNavClick = onBottomNavClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onSearchChange: (String) -> Unit,
    onFilterSelected: (TaskFilter) -> Unit,
    onToggleCompleted: (Task) -> Unit,
    onAddTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onRetry: () -> Unit,
    onTaskClick: (taskId: String) -> Unit,
    onBackClick: () -> Unit,
    onBottomNavClick: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = { MatomeTopBar(title = "All tasks", onBackClick = onBackClick) },
        bottomBar = { MatomeBottomBar(currentRoute = Routes.TASKS, onItemClick = onBottomNavClick) },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {

            when (val state = uiState) {

//                 1. Loading -> spinner
                is TasksUiState.Loading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

                // 2. Error -> message + Retry button
                is TasksUiState.Error -> Column(
                    modifier = Modifier.fillMaxSize().padding(Spacing.m),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(stringResource(state.messageRes), color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry, modifier = Modifier.padding(top = Spacing.s)) {
                        Text("Retry")
                    }
                }

                // 3. Success -> search, filters, list
                // R2
                is TasksUiState.Success -> {
                    var newTitle by rememberSaveable { mutableStateOf("") }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text(stringResource(R.string.tasks_add_hint)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                onAddTask(newTitle)
                                newTitle = ""
                            },
                            enabled = newTitle.isNotBlank(),
                            modifier = Modifier.padding(start = Spacing.s),
                        ) {
                            Text(stringResource(R.string.tasks_add))
                        }
                    }

                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = onSearchChange,
                        label = { Text("Search tasks") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.m),
                    )

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Spacing.m, vertical = Spacing.s),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    ) {
                        items(TaskFilter.entries) { filter ->
                            FilterChip(
                                selected = filter == state.selectedFilter,
                                onClick = { onFilterSelected(filter) },
                                label = { Text(filter.label) },
                            )
                        }
                    }

                    if (state.tasks.isEmpty()) {
                        EmptyState(
                            title = "No tasks here",
                            message = "Nothing matches your search or the \"${state.selectedFilter.label}\" filter.",
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(Spacing.m),
                            verticalArrangement = Arrangement.spacedBy(Spacing.s),
                        ) {
                            items(state.tasks, key = { it.id }) { task ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(
                                        checked = task.isCompleted,
                                        onCheckedChange = { onToggleCompleted(task) },
                                    )
                                    TaskCard(
                                        task = task,
                                        course = state.courses.find { it.id == task.courseId },
                                        onClick = { onTaskClick(task.id) },
                                        modifier = Modifier.weight(1f),
                                    )
                                    IconButton(onClick = { onDeleteTask(task.id) }) {
                                        Icon(
                                            imageVector = Icons.Filled.Delete,
                                            contentDescription = stringResource(R.string.tasks_delete),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewTasks(state: TasksUiState) {
    MatomeTheme {
        TasksScreen(
            uiState = state,
            onSearchChange = {}, onFilterSelected = {}, onToggleCompleted = {}, onRetry = {},
            onAddTask = {}, onDeleteTask = {},
            onTaskClick = {}, onBackClick = {}, onBottomNavClick = {},
        )
    }
}

@Preview(showBackground = true, name = "Loading")
@Composable
private fun TasksLoadingPreview() = PreviewTasks(TasksUiState.Loading)

@Preview(showBackground = true, name = "Content")
@Composable
private fun TasksContentPreview() = PreviewTasks(
    TasksUiState.Success(tasks = SampleData.tasks, courses = SampleData.courses)
)

@Preview(showBackground = true, name = "Empty")
@Composable
private fun TasksEmptyPreview() = PreviewTasks(
    TasksUiState.Success(tasks = emptyList(), courses = SampleData.courses, searchQuery = "xyz")
)

@Preview(showBackground = true, name = "Error")
@Composable
private fun TasksErrorPreview() = PreviewTasks(
    TasksUiState.Error(R.string.tasks_error_network)
)
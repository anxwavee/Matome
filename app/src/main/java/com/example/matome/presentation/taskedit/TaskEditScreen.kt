package com.example.matome.presentation.taskedit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.todayDate
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.formatDate
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskEditRoute(
    taskId: String,
    onBackClick: () -> Unit,
    viewModel: TaskEditViewModel = koinViewModel(parameters = { parametersOf(taskId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onBackClick()
    }

    TaskEditScreen(
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onCourseSelected = viewModel::onCourseSelected,
        onDueDateSelected = viewModel::onDueDateSelected,
        onSave = viewModel::onSave,
        onRetryLoad = viewModel::onRetryLoad,
        onBackClick = onBackClick,
    )
}

@Composable
fun TaskEditScreen(
    state: TaskEditUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCourseSelected: (String?) -> Unit,
    onDueDateSelected: (Long?) -> Unit,
    onSave: () -> Unit,
    onRetryLoad: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            MatomeTopBar(
                title = stringResource(if (state.isEditing) R.string.task_edit else R.string.task_new),
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when {
            state.isLoading -> LoadingState(modifier = contentModifier)
            state.loadErrorRes != null -> ErrorState(
                messageRes = state.loadErrorRes,
                onRetry = onRetryLoad,
                modifier = contentModifier,
            )
            else -> TaskForm(
                state = state,
                onTitleChange = onTitleChange,
                onDescriptionChange = onDescriptionChange,
                onCourseSelected = onCourseSelected,
                onDueDateSelected = onDueDateSelected,
                onSave = onSave,
                modifier = contentModifier,
            )
        }
    }
}

@Composable
private fun TaskForm(
    state: TaskEditUiState,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onCourseSelected: (String?) -> Unit,
    onDueDateSelected: (Long?) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.m),
    ) {
        OutlinedTextField(
            value = state.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.task_title)) },
            singleLine = true,
            isError = state.titleError != null,
            supportingText = {
                if (state.titleError != null) {
                    Text(stringResource(state.titleError))
                } else {
                    Text(stringResource(R.string.char_counter, state.title.length, MAX_TITLE_LENGTH))
                }
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = state.description,
            onValueChange = onDescriptionChange,
            label = { Text(stringResource(R.string.task_description)) },
            minLines = 3,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            modifier = Modifier.fillMaxWidth(),
        )

        Text(text = stringResource(R.string.task_course), style = MaterialTheme.typography.titleSmall)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            item {
                FilterChip(
                    selected = state.courseId == null,
                    onClick = { onCourseSelected(null) },
                    label = { Text(stringResource(R.string.task_no_course)) },
                )
            }
            items(state.courses, key = { it.id }) { course ->
                FilterChip(
                    selected = state.courseId == course.id,
                    onClick = { onCourseSelected(course.id) },
                    label = { Text(course.name) },
                )
            }
        }

        Text(text = stringResource(R.string.task_deadline), style = MaterialTheme.typography.titleSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1f)) {
                Icon(imageVector = Icons.Filled.DateRange, contentDescription = null)
                Text(
                    text = state.dueDate?.let { formatDate(it) } ?: stringResource(R.string.task_pick_date),
                    modifier = Modifier.padding(start = Spacing.s),
                )
            }
            if (state.dueDate != null) {
                IconButton(onClick = { onDueDateSelected(null) }) {
                    Icon(imageVector = Icons.Filled.Clear, contentDescription = stringResource(R.string.task_clear_date))
                }
            }
        }

        Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.action_save))
        }
    }

    if (showDatePicker) {
        DueDatePickerDialog(
            initialDate = state.dueDate,
            onDateSelected = onDueDateSelected,
            onDismiss = { showDatePicker = false },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DueDatePickerDialog(
    initialDate: Long?,
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDate ?: todayDate())

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    onDateSelected(datePickerState.selectedDateMillis)
                    onDismiss()
                }
            ) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    ) {
        DatePicker(state = datePickerState)
    }
}

@PreviewLightDark
@Composable
private fun TaskEditScreenPreview() {
    MatomeTheme {
        TaskEditScreen(
            state = TaskEditUiState(
                title = "",
                titleError = R.string.error_title_required,
                courseId = "1",
                dueDate = todayDate(),
                courses = PreviewData.courses,
            ),
            onTitleChange = {}, onDescriptionChange = {}, onCourseSelected = {}, onDueDateSelected = {},
            onSave = {}, onRetryLoad = {}, onBackClick = {},
        )
    }
}

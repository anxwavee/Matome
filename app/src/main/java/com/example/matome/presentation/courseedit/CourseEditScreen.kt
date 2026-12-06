package com.example.matome.presentation.courseedit

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.CourseColor
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.components.CourseCover
import com.example.matome.presentation.components.ErrorState
import com.example.matome.presentation.components.LoadingState
import com.example.matome.presentation.components.MatomeTopBar
import com.example.matome.presentation.components.SectionHeader
import com.example.matome.presentation.components.coverRes
import com.example.matome.presentation.components.infoLine
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private val CoverHeight = 100.dp
private val ChipIconSize = 18.dp

@Composable
fun CourseEditRoute(
    courseId: String,
    onBackClick: () -> Unit,
    viewModel: CourseEditViewModel = koinViewModel(parameters = { parametersOf(courseId) }),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onBackClick()
    }

    CourseEditScreen(
        state = state,
        onNameChange = viewModel::onNameChange,
        onTeacherChange = viewModel::onTeacherChange,
        onRoomChange = viewModel::onRoomChange,
        onColorSelected = viewModel::onColorSelected,
        onCoverSelected = viewModel::onCoverSelected,
        onCatalogCourseSelected = viewModel::onCatalogCourseSelected,
        onRetryCatalog = viewModel::onRetryCatalog,
        onSave = viewModel::onSave,
        onRetryLoad = viewModel::onRetryLoad,
        onBackClick = onBackClick,
    )
}

@Composable
fun CourseEditScreen(
    state: CourseEditUiState,
    onNameChange: (String) -> Unit,
    onTeacherChange: (String) -> Unit,
    onRoomChange: (String) -> Unit,
    onColorSelected: (CourseColor) -> Unit,
    onCoverSelected: (String) -> Unit,
    onCatalogCourseSelected: (Course) -> Unit,
    onRetryCatalog: () -> Unit,
    onSave: () -> Unit,
    onRetryLoad: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            MatomeTopBar(
                title = stringResource(if (state.isEditing) R.string.course_edit else R.string.course_new),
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
            else -> Column(
                modifier = contentModifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.m),
            ) {
                CourseForm(
                    state = state,
                    onNameChange = onNameChange,
                    onTeacherChange = onTeacherChange,
                    onRoomChange = onRoomChange,
                    onColorSelected = onColorSelected,
                    onCoverSelected = onCoverSelected,
                )
                Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.action_save))
                }
                if (!state.isEditing) {
                    CatalogSection(
                        state = state,
                        onCourseSelected = onCatalogCourseSelected,
                        onRetry = onRetryCatalog,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseForm(
    state: CourseEditUiState,
    onNameChange: (String) -> Unit,
    onTeacherChange: (String) -> Unit,
    onRoomChange: (String) -> Unit,
    onColorSelected: (CourseColor) -> Unit,
    onCoverSelected: (String) -> Unit,
) {
    CourseCover(
        course = Course(name = state.name, color = state.color, cover = state.cover),
        modifier = Modifier
            .fillMaxWidth()
            .height(CoverHeight)
            .clip(MaterialTheme.shapes.large),
    )

    OutlinedTextField(
        value = state.name,
        onValueChange = onNameChange,
        label = { Text(stringResource(R.string.course_name)) },
        singleLine = true,
        isError = state.nameError != null,
        supportingText = {
            if (state.nameError != null) {
                Text(stringResource(state.nameError))
            } else {
                Text(stringResource(R.string.char_counter, state.name.length, MAX_COURSE_NAME_LENGTH))
            }
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.teacher,
        onValueChange = onTeacherChange,
        label = { Text(stringResource(R.string.course_teacher)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.room,
        onValueChange = onRoomChange,
        label = { Text(stringResource(R.string.course_room)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        modifier = Modifier.fillMaxWidth(),
    )

    Text(text = stringResource(R.string.course_color), style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        CourseColor.entries.forEach { color ->
            FilterChip(
                selected = state.color == color,
                onClick = { onColorSelected(color) },
                label = { Text(stringResource(color.labelRes())) },
            )
        }
    }

    Text(text = stringResource(R.string.course_icon), style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
        courseCovers.forEach { cover ->
            FilterChip(
                selected = state.cover == cover,
                onClick = { onCoverSelected(cover) },
                label = {
                    Image(
                        painter = painterResource(coverRes(cover)),
                        contentDescription = stringResource(coverLabelRes(cover)),
                        colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
                        modifier = Modifier.size(ChipIconSize),
                    )
                },
            )
        }
    }
}

@Composable
private fun CatalogSection(
    state: CourseEditUiState,
    onCourseSelected: (Course) -> Unit,
    onRetry: () -> Unit,
) {
    SectionHeader(title = stringResource(R.string.course_catalog))
    Text(
        text = stringResource(R.string.course_catalog_hint),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    when {
        state.catalog.isNotEmpty() -> state.catalog.forEach { course ->
            CatalogItem(course = course, onClick = { onCourseSelected(course) })
        }
        state.isCatalogLoading -> CircularProgressIndicator()
        state.catalogFailed -> Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.courses_error),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatalogItem(course: Course, onClick: () -> Unit) {
    OutlinedCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(Spacing.m)) {
            Text(text = course.name, style = MaterialTheme.typography.titleMedium)
            Text(
                text = course.infoLine(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@StringRes
private fun CourseColor.labelRes(): Int = when (this) {
    CourseColor.Blue -> R.string.color_blue
    CourseColor.Green -> R.string.color_green
    CourseColor.Yellow -> R.string.color_yellow
}

@StringRes
private fun coverLabelRes(cover: String): Int = when (cover) {
    "cover_android" -> R.string.icon_code
    "cover_ml" -> R.string.icon_ml
    "cover_algorithms" -> R.string.icon_algorithms
    else -> R.string.icon_book
}

@PreviewLightDark
@Composable
private fun CourseEditScreenPreview() {
    MatomeTheme {
        CourseEditScreen(
            state = CourseEditUiState(name = "Android Development", catalog = PreviewData.courses),
            onNameChange = {}, onTeacherChange = {}, onRoomChange = {}, onColorSelected = {},
            onCoverSelected = {}, onCatalogCourseSelected = {}, onRetryCatalog = {}, onSave = {},
            onRetryLoad = {}, onBackClick = {},
        )
    }
}

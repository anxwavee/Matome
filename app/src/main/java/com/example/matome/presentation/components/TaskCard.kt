package com.example.matome.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.example.matome.R
import com.example.matome.domain.model.Course
import com.example.matome.domain.model.Task
import com.example.matome.domain.model.isUrgent
import com.example.matome.presentation.PreviewData
import com.example.matome.presentation.theme.MatomeTheme
import com.example.matome.presentation.theme.Spacing
import com.example.matome.presentation.theme.accent

private val CourseBarWidth = 6.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskCard(
    task: Task,
    course: Course?,
    onClick: () -> Unit,
    onToggleCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val courseColor = course?.color?.accent() ?: MaterialTheme.colorScheme.outline
    val checkboxLabel = stringResource(R.string.task_mark_done)

    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(CourseBarWidth)
                    .fillMaxHeight()
                    .background(courseColor)
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Text(
                    text = course?.name ?: stringResource(R.string.task_no_course),
                    style = MaterialTheme.typography.labelMedium,
                    color = courseColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = dueDateText(task),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = timeLeftText(task),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (task.isUrgent()) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggleCompleted() },
                modifier = Modifier
                    .padding(end = Spacing.xs)
                    .semantics { contentDescription = checkboxLabel },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun TaskCardPreview() {
    MatomeTheme {
        Surface {
            Column(
                modifier = Modifier.padding(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.s),
            ) {
                PreviewData.tasks.forEach { task ->
                    TaskCard(
                        task = task,
                        course = PreviewData.courses.find { it.id == task.courseId },
                        onClick = {},
                        onToggleCompleted = {},
                    )
                }
            }
        }
    }
}

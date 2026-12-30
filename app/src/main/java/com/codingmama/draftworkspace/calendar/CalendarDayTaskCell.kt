package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskStatus
import com.codingmama.draftworkspace.tasks.TaskTypeOption

private fun lightTintColor(accent: Color, mixPercent: Float): Color {
    val weight = (mixPercent / 100f).coerceIn(0f, 1f)
    return lerp(Color.White, accent, weight)
}

@Composable
fun CalendarDayTaskCell(
    task: TaskItem,
    taskType: TaskTypeOption?,
    overlapMinutes: Int,
    uiState: CalendarUiState,
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompactMode = uiState.selectedMode == CalendarMode.WEEK ||
            uiState.selectedMode == CalendarMode.MONTH

    val isDone = task.status == TaskStatus.DONE
    val mixPercent = if (isDone) 8f else 3f

    val accent: Color = remember(taskType, task.taskTypeId) {
        extractTaskTypeColor(taskType) ?: DefaultTaskAccent
    }
    val softBackground: Color = remember(accent, mixPercent) {
        lightTintColor(accent, mixPercent)
    }

    val shape = RoundedCornerShape(6.dp)

    Surface(
        shape = shape,
        color = softBackground,
        border = BorderStroke(1.dp, accent),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left accent bar (matches CSS border-left: 5px)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accent)
            )

            if (isCompactMode) {
                CompactContent(
                    task = task,
                    accent = accent,
                    isDone = isDone,
                    overlapMinutes = overlapMinutes,
                    onToggleStatus = onToggleStatus,
                    modifier = Modifier.weight(1f)
                )
            } else {
                DayContent(
                    task = task,
                    accent = accent,
                    isDone = isDone,
                    overlapMinutes = overlapMinutes,
                    onToggleStatus = onToggleStatus,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/* ============================================================
   DAY MODE — single row: checkbox | details | stars | duration
   ============================================================ */
@Composable
private fun DayContent(
    task: TaskItem,
    accent: Color,
    isDone: Boolean,
    overlapMinutes: Int,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskCheckbox(
            accent = accent,
            isDone = isDone,
            onToggleStatus = onToggleStatus,
            modifier = Modifier.align(Alignment.CenterVertically)
        )

        Text(
            text = task.taskDetails,
            style = MaterialTheme.typography.bodyMedium,
            color = CellInkColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .align(Alignment.CenterVertically)
        )

        val stars = task.difficultyLevel.toInt().coerceIn(0, 5)
        if (stars > 0) {
            StarRow(
                stars = stars,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }

        DurationPill(
            minutes = overlapMinutes,
            modifier = Modifier.align(Alignment.CenterVertically)
        )
    }
}

/* ============================================================
   WEEK / MONTH MODE — 3 rows:
   1) checkbox + duration pill
   2) multi-line details
   3) star rating
   ============================================================ */
@Composable
private fun CompactContent(
    task: TaskItem,
    accent: Color,
    isDone: Boolean,
    overlapMinutes: Int,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Row 1: checkbox on the left, duration pill pushed right
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TaskCheckbox(
                accent = accent,
                isDone = isDone,
                onToggleStatus = onToggleStatus,
                compact = true
            )
            DurationPill(
                minutes = overlapMinutes,
                compact = true
            )
        }

        // Row 2: full-width details, multi-line with preserved newlines
        Text(
            text = task.taskDetails,
            style = MaterialTheme.typography.bodySmall,
            color = CellInkColor,
            maxLines = 6,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth()
        )

        // Row 3: stars (only if > 0)
        val stars = task.difficultyLevel.toInt().coerceIn(0, 5)
        if (stars > 0) {
            StarRow(
                stars = stars,
                compact = true
            )
        }
    }
}

/* ============================================================
   Shared sub-composables
   ============================================================ */

@Composable
private fun TaskCheckbox(
    accent: Color,
    isDone: Boolean,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val size = if (compact) 20.dp else 24.dp
    val iconSize = if (compact) 16.dp else 18.dp
    Box(
        modifier = modifier
            .size(size)
            .clickable(
                role = Role.Checkbox,
                onClick = onToggleStatus
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircleOutline,
            contentDescription = if (isDone) "Completed" else "Mark completed",
            tint = accent,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
private fun StarRow(
    stars: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val iconSize = if (compact) 12.dp else 14.dp
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(stars) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = StarGoldColor,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

@Composable
private fun DurationPill(
    minutes: Int,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(4.dp),
        color = Color.White,
        border = BorderStroke(1.dp, DurationPillBorderColor.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Text(
            text = "$minutes min",
            style = if (compact) MaterialTheme.typography.labelSmall
            else MaterialTheme.typography.labelSmall,
            color = CellInkColor,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(
                horizontal = if (compact) 5.dp else 6.dp,
                vertical = if (compact) 1.dp else 2.dp
            )
        )
    }
}
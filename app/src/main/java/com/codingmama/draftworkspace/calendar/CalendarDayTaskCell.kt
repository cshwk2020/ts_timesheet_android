package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
    onClick: () -> Unit,
    onToggleStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDone = task.status == TaskStatus.DONE
    val mixPercent = if (isDone) 8f else 3f

    //android.util.Log.e("DayCellColor", "DEBUG...DayCellColor...${taskType?.colorHex}")

    val accent: Color = remember(taskType, task.taskTypeId) {
        extractTaskTypeColor(taskType) ?: DefaultTaskAccent
    }
    //android.util.Log.e("DayCellColor", "DEBUG...DayCellColor...${accent}")

    val softBackground: Color = remember(accent, mixPercent) {
        lightTintColor(accent, mixPercent)
    }
    //android.util.Log.e("DayCellColor", "DEBUG...softBackground...${softBackground}")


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
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent)
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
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
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = task.taskDetails,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CellInkColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val stars = task.difficultyLevel.toInt().coerceIn(0, 5)
                if (stars > 0) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        repeat(stars) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarGoldColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, DurationPillBorderColor.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "$overlapMinutes min",
                        style = MaterialTheme.typography.labelSmall,
                        color = CellInkColor,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}
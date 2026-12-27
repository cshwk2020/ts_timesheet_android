package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.sync.SyncStatus
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskStatus
import com.codingmama.draftworkspace.tasks.TaskTypeOption

val CoffeeDefault = Color(0xFF4A2815)

fun parseHexColorOrDefault(hex: String?, fallback: Color = CoffeeDefault): Color {
    if (hex.isNullOrBlank()) return fallback
    return runCatching {
        val cleaned = hex.trim().removePrefix("#")
        val full = when (cleaned.length) {
            3 -> cleaned.map { "$it$it" }.joinToString("")
            6 -> cleaned
            8 -> cleaned.drop(2)
            else -> return fallback
        }
        Color(0xFF000000 or full.toLong(16))
    }.getOrDefault(fallback)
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
    val accent = parseHexColorOrDefault(taskType?.colorHex)
    val isDone = task.status == TaskStatus.DONE
    val bgTint = accent.copy(alpha = if (isDone) 0.10f else 0.05f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        color = bgTint,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isDone) Icons.Outlined.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (isDone) "Completed" else "Planned",
                tint = accent,
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onToggleStatus)
            )

            Text(
                text = task.taskDetails,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (task.difficultyLevel > 0) {
                Text(
                    text = "★ ${task.difficultyLevel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = "%02d min".format(overlapMinutes),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            when (task.syncStatus) {
                SyncStatus.SAVING -> CircularProgressIndicator(
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                SyncStatus.ERROR -> IconButton(
                    onClick = onToggleStatus,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = "Retry sync",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
                SyncStatus.SUCCESS -> Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = "Synced",
                    tint = Color(0xFF4D7C0F),
                    modifier = Modifier.size(15.dp)
                )
                SyncStatus.IDLE -> Unit
            }
        }
    }
}


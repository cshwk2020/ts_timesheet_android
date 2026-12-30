package com.codingmama.draftworkspace.calendar.day

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.calendar.CalendarDayTaskCell
import com.codingmama.draftworkspace.calendar.CalendarUiEvent
import com.codingmama.draftworkspace.calendar.CalendarUiState
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskTypeOption
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun CalendarDayModeScreen(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    zoneId: ZoneId = ZoneId.systemDefault()
) {
    val selectedDate: LocalDate = uiState.selectedDate
    val tasks: List<TaskItem> = uiState.tasks

    val resolvedTaskTypesById: Map<String, TaskTypeOption> =
        remember(uiState.taskTypes) {
            uiState.taskTypes
                .filter { it.id.isNotBlank() }
                .associateBy { it.id.trim() }
        }

    val dayTasks = remember(tasks, selectedDate, zoneId) {
        val dayStartMs = selectedDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
        val dayEndMs = selectedDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
        tasks.filter { task ->
            task.toTimestampMs > dayStartMs && task.fromTimestampMs < dayEndMs
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .background(SlotBackgroundColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .border(1.dp, GridLineColor)
    ) {
        items(
            items = DayGridHours,
            key = { hour -> hour }
        ) { hour ->
            val hourStartMs = selectedDate.atTime(hour, 0).atZone(zoneId).toInstant().toEpochMilli()
            val hourEndMs = selectedDate.atTime((hour + 1) % 24, 0)
                .let {
                    if (hour == 23) selectedDate.plusDays(1).atStartOfDay(zoneId)
                    else it.atZone(zoneId)
                }
                .toInstant()
                .toEpochMilli()

            val hourTasks = remember(dayTasks, hourStartMs, hourEndMs) {
                dayTasks.filter { task ->
                    task.fromTimestampMs < hourEndMs && task.toTimestampMs > hourStartMs
                }
            }

            val hourLabel = "%02d:00 - %02d:00".format(hour, (hour + 1) % 24)
            val isLastRow = hour == 23

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .heightIn(min = 50.dp)
                    .drawWithContent {
                        drawContent()

                        val stroke = 1.dp.toPx()
                        val railWidthPx = 116.dp.toPx()
                        drawLine(
                            color = GridLineColor,
                            start = Offset(railWidthPx, 0f),
                            end = Offset(railWidthPx, size.height),
                            strokeWidth = stroke
                        )
                        if (!isLastRow) {
                            val y = size.height - stroke / 2f
                            drawLine(
                                color = GridLineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke
                            )
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .width(116.dp)
                        .fillMaxHeight()
                        .background(RailBackgroundColor)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.TopStart
                ) {
                    Text(
                        text = hourLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = RailInkColor,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(SlotBackgroundColor)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    hourTasks.forEach { task ->
                        val overlapStart = maxOf(task.fromTimestampMs, hourStartMs)
                        val overlapEnd = minOf(task.toTimestampMs, hourEndMs)
                        val overlapMinutes = ((overlapEnd - overlapStart) / 60_000L)
                            .coerceAtLeast(0L)
                            .toInt()

                        val lookupKey = task.taskTypeId.trim()
                        val matchedTaskType = resolvedTaskTypesById[lookupKey]
                            ?: resolvedTaskTypesById.entries.firstOrNull {
                                it.key.equals(lookupKey, ignoreCase = true)
                            }?.value

                        CalendarDayTaskCell(
                            task = task,
                            taskType = matchedTaskType,
                            overlapMinutes = overlapMinutes,
                            uiState = uiState,
                            onClick = {
                                onEvent(CalendarUiEvent.OpenEditTaskSheet(task.id))
                            },
                            onToggleStatus = {
                                onEvent(CalendarUiEvent.ToggleTaskStatus(task.id))
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (hourTasks.isEmpty()) 36.dp else 28.dp)
                            .clickable {
                                onEvent(CalendarUiEvent.OpenAddTaskSheet(selectedDate, hour))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (hourTasks.isEmpty()) "Click to add task..." else "+ Add task...",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlaceholderInkColor
                        )
                    }
                }
            }
        }
    }
}


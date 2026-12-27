package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.tasks.*
import java.time.*

private val DayGridHours: List<Int> = (0..23).toList()

private val GridLineColor = Color(0xFFC8BEB3)
private val RailBackgroundColor = Color(0xFFE7E0D7)
private val SlotBackgroundColor = Color(0xFFF6F2EC)
private val RailInkColor = Color(0xFF2B1D12)
private val PlaceholderInkColor = Color(0xFF8C7E73)

@Composable
fun CalendarDayModeScreen(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    selectedDate: LocalDate = LocalDate.now(),
    taskTypesById: Map<String, TaskTypeOption> = emptyMap(),
    onOpenSlotEditor: ((date: LocalDate, hour: Int) -> Unit)? = null,
    onOpenTaskEditor: ((TaskItem) -> Unit)? = null,
    zoneId: ZoneId = ZoneId.systemDefault()
) {
    val tasks: List<TaskItem> = uiState.tasks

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
                    .drawBehind {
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

                        CalendarDayTaskCell(
                            task = task,
                            taskType = taskTypesById[task.taskTypeId],
                            overlapMinutes = overlapMinutes,
                            onClick = {
                                if (onOpenTaskEditor != null) {
                                    onOpenTaskEditor(task)
                                } else {
                                    onEvent(CalendarUiEvent.SaveTask(task))
                                }
                            },
                            onToggleStatus = {
                                val nextStatus = if (task.status == TaskStatus.DONE) {
                                    TaskStatus.PLANNED
                                } else {
                                    TaskStatus.DONE
                                }
                                onEvent(CalendarUiEvent.SaveTask(task.copy(status = nextStatus)))
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (hourTasks.isEmpty()) 36.dp else 28.dp)
                            .clickable(enabled = onOpenSlotEditor != null) {
                                onOpenSlotEditor?.invoke(selectedDate, hour)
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
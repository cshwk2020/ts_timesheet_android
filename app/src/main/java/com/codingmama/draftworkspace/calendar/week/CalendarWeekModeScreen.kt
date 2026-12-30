package com.codingmama.draftworkspace.calendar.week

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.calendar.CalendarDayTaskCell
import com.codingmama.draftworkspace.calendar.CalendarUiEvent
import com.codingmama.draftworkspace.calendar.CalendarUiState
import com.codingmama.draftworkspace.calendar.month.CalendarMonthModeScreen
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.sync.SyncStatus
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskStatus
import com.codingmama.draftworkspace.tasks.TaskTypeOption
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

private val WeekHours: List<Int> = (0..23).toList()
private val TimeRailWidth: Dp = 112.dp
private val DayColumnMinWidth: Dp = 120.dp

@Composable
fun CalendarWeekModeScreen(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    zoneId: ZoneId = ZoneId.systemDefault()
) {
    val selectedDate: LocalDate = uiState.selectedDate
    val tasks: List<TaskItem> = uiState.tasks

    val taskTypesById: Map<String, TaskTypeOption> = remember(uiState.taskTypes) {
        uiState.taskTypes
            .filter { it.id.isNotBlank() }
            .associateBy { it.id.trim() }
    }

    val weekDays: List<LocalDate> = remember(selectedDate) {
        val sunday = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
        (0..6).map { sunday.plusDays(it.toLong()) }
    }

    val weekStartMs = remember(weekDays) {
        weekDays.first().atStartOfDay(zoneId).toInstant().toEpochMilli()
    }
    val weekEndMs = remember(weekDays) {
        weekDays.last().plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    val weekTasks = remember(tasks, weekStartMs, weekEndMs) {
        tasks.filter { it.toTimestampMs > weekStartMs && it.fromTimestampMs < weekEndMs }
    }

    val today = LocalDate.now(zoneId)
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlotBackgroundColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .border(1.dp, GridLineColor)
    ) {
        // Sticky weekday header row outside LazyColumn
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .background(SlotBackgroundColor)
        ) {
            Box(
                modifier = Modifier
                    .width(TimeRailWidth)
                    .height(56.dp)
                    .background(RailBackgroundColor)
                    .drawWithContent {
                        drawContent()
                        val stroke = 1.dp.toPx()
                        drawLine(
                            color = GridLineColor,
                            start = Offset(size.width - stroke / 2f, 0f),
                            end = Offset(size.width - stroke / 2f, size.height),
                            strokeWidth = stroke
                        )
                        val y = size.height - stroke / 2f
                        drawLine(
                            color = GridLineColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = stroke
                        )
                    }
            )

            weekDays.forEachIndexed { index, day ->
                val isToday = day == today
                val isLastCol = index == weekDays.lastIndex
                Column(
                    modifier = Modifier
                        .width(DayColumnMinWidth)
                        .height(56.dp)
                        .background(if (isToday) Color(0xFFF6ECE1) else Color.White)
                        .drawWithContent {
                            drawContent()
                            val stroke = 1.dp.toPx()
                            if (!isLastCol) {
                                drawLine(
                                    color = GridLineColor,
                                    start = Offset(size.width - stroke / 2f, 0f),
                                    end = Offset(size.width - stroke / 2f, size.height),
                                    strokeWidth = stroke
                                )
                            }
                            val y = size.height - stroke / 2f
                            drawLine(
                                color = GridLineColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = stroke
                            )
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = day.dayOfWeek.name.take(3),
                        style = MaterialTheme.typography.labelSmall,
                        color = RailInkColor.copy(alpha = 0.7f)
                    )
                    if (isToday) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Coffee,
                                contentDescription = null,
                                tint = Color(0xFF4A2815),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = day.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF2C180C)
                            )
                        }
                    } else {
                        Text(
                            text = day.dayOfMonth.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            color = RailInkColor
                        )
                    }
                }
            }
        }

        // Body rows
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(
                items = WeekHours,
                key = { hour -> "week-hour-$hour" }
            ) { hour ->
                val isLastRow = hour == 23
                val hourLabel = "%02d:00 - %02d:00".format(hour, (hour + 1) % 24)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .heightIn(min = 50.dp)
                        .horizontalScroll(scrollState)
                ) {
                    Box(
                        modifier = Modifier
                            .width(TimeRailWidth)
                            .fillMaxHeight()
                            .background(RailBackgroundColor)
                            .drawWithContent {
                                drawContent()
                                val stroke = 1.dp.toPx()
                                drawLine(
                                    color = GridLineColor,
                                    start = Offset(size.width - stroke / 2f, 0f),
                                    end = Offset(size.width - stroke / 2f, size.height),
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
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Text(
                            text = hourLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = RailInkColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    weekDays.forEachIndexed { dayIndex, day ->
                        val isLastCol = dayIndex == weekDays.lastIndex
                        val dayStartMs = day.atTime(hour, 0)
                            .atZone(zoneId).toInstant().toEpochMilli()
                        val dayEndDate = if (hour == 23) day.plusDays(1) else day
                        val dayEndMs = dayEndDate.atTime((hour + 1) % 24, 0)
                            .atZone(zoneId).toInstant().toEpochMilli()

                        val cellTasks = remember(weekTasks, dayStartMs, dayEndMs) {
                            weekTasks.filter { task ->
                                task.fromTimestampMs < dayEndMs && task.toTimestampMs > dayStartMs
                            }
                        }

                        Column(
                            modifier = Modifier
                                .width(DayColumnMinWidth)
                                .fillMaxHeight()
                                .background(SlotBackgroundColor)
                                .drawWithContent {
                                    drawContent()
                                    val stroke = 1.dp.toPx()
                                    if (!isLastCol) {
                                        drawLine(
                                            color = GridLineColor,
                                            start = Offset(size.width - stroke / 2f, 0f),
                                            end = Offset(size.width - stroke / 2f, size.height),
                                            strokeWidth = stroke
                                        )
                                    }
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
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            if (cellTasks.isEmpty()) {

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 24.dp)
                                        .clickable {
                                            onEvent(CalendarUiEvent.OpenAddTaskSheet(day, hour))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add task",
                                        tint = PlaceholderInkColor.copy(alpha = 0.45f),
                                        modifier = Modifier.size(18.dp)
                                    )

                                }
                            }


                            cellTasks.forEach { task ->
                                val overlapStart = maxOf(task.fromTimestampMs, dayStartMs)
                                val overlapEnd = minOf(task.toTimestampMs, dayEndMs)
                                val overlapMinutes = ((overlapEnd - overlapStart) / 60_000L)
                                    .coerceAtLeast(0L)
                                    .toInt()

                                val lookupKey = task.taskTypeId.trim()
                                val matchedTaskType = taskTypesById[lookupKey]
                                    ?: taskTypesById.entries.firstOrNull {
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


                            if (cellTasks.isNotEmpty()) {

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 20.dp)
                                        .clickable {
                                            onEvent(CalendarUiEvent.OpenAddTaskSheet(day, hour))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add task",
                                        tint = PlaceholderInkColor.copy(alpha = 0.45f),
                                        modifier = Modifier.size(18.dp)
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





@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CalendarWeekModeScreenPreview() {
    val zoneId = ZoneId.of("Asia/Hong_Kong")
    val selectedDate = LocalDate.of(2026, 12, 29)

    val taskTypes = listOf(
        TaskTypeOption(
            id = "work",
            name = "Work",
            colorHex = "#4A2815" // adjust field names to match your TaskTypeOption
        ),
        TaskTypeOption(
            id = "dev",
            name = "Dev",
            colorHex = "#6D4C41"
        )
    )

    val sampleTasks = listOf(
        TaskItem(
            id = "t1",
            taskDetails = "Morning Standup & Coffee",
            taskTypeId = "work",
            fromTimestampMs = LocalDate.of(2026, 12, 28)
                .atTime(9, 0).atZone(zoneId).toInstant().toEpochMilli(),
            toTimestampMs = LocalDate.of(2026, 12, 28)
                .atTime(10, 0).atZone(zoneId).toInstant().toEpochMilli(),
            status = TaskStatus.DONE,
            difficultyLevel = 3.0,
            syncStatus = SyncStatus.IDLE
        ),
        TaskItem(
            id = "t2",
            taskDetails = "Auth Gate Review",
            taskTypeId = "dev",
            fromTimestampMs = LocalDate.of(2026, 12, 29)
                .atTime(14, 0).atZone(zoneId).toInstant().toEpochMilli(),
            toTimestampMs = LocalDate.of(2026, 12, 29)
                .atTime(15, 30).atZone(zoneId).toInstant().toEpochMilli(),
            status = TaskStatus.DONE,
            difficultyLevel = 3.0,
            syncStatus = SyncStatus.IDLE

        )
    )

    val previewState = CalendarUiState(
        selectedDate = selectedDate,
        tasks = sampleTasks,
        taskTypes = taskTypes
    )

    MaterialTheme {
        CalendarWeekModeScreen(
            uiState = previewState,
            onEvent = {},
            zoneId = zoneId
        )
    }
}


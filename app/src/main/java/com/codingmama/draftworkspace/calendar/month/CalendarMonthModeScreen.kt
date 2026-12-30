package com.codingmama.draftworkspace.calendar.month

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.*
import androidx.compose.ui.tooling.preview.Preview
import java.time.*
import com.codingmama.draftworkspace.calendar.CalendarDayTaskCell
import com.codingmama.draftworkspace.calendar.CalendarUiEvent
import com.codingmama.draftworkspace.calendar.CalendarUiState
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.common.MonthDay
import com.codingmama.draftworkspace.sync.SyncStatus
import com.codingmama.draftworkspace.tasks.*


private val MonthDayColumnMinWidth: Dp = 105.dp

@Composable
fun CalendarMonthModeScreen(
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

    val month = remember(selectedDate) { YearMonth.from(selectedDate) }

    // Build 6-week grid starting Sunday of week containing first of month
    val weeks: List<List<MonthDay>> = remember(month) {
        val firstOfMonth = month.atDay(1)
        val lastOfMonth = month.atEndOfMonth()
        val leadingDays = when (firstOfMonth.dayOfWeek) {
            DayOfWeek.SUNDAY -> 0
            DayOfWeek.MONDAY -> 1
            DayOfWeek.TUESDAY -> 2
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 4
            DayOfWeek.FRIDAY -> 5
            DayOfWeek.SATURDAY -> 6
        }
        val trailingDays = when (lastOfMonth.dayOfWeek) {
            DayOfWeek.SUNDAY -> 0
            DayOfWeek.MONDAY -> 5
            DayOfWeek.TUESDAY -> 4
            DayOfWeek.WEDNESDAY -> 3
            DayOfWeek.THURSDAY -> 2
            DayOfWeek.FRIDAY -> 1
            DayOfWeek.SATURDAY -> 0
        }
        val gridStart = firstOfMonth.minusDays(leadingDays.toLong())

        val totalDays = leadingDays + month.lengthOfMonth() + trailingDays
        val result = mutableListOf<List<MonthDay>>()
        var currentWeek = mutableListOf<MonthDay>()
        for (i in 0 until totalDays) {
            val d = gridStart.plusDays(i.toLong())
            currentWeek.add(MonthDay(date = d, inMonth = YearMonth.from(d) == month))
            if (currentWeek.size == 7) {
                result.add(currentWeek.toList())
                currentWeek = mutableListOf()
            }
        }
        result
    }

    val monthStartMs = remember(month) {
        month.atDay(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }
    val monthEndMs = remember(month) {
        month.atEndOfMonth().plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()
    }

    val monthTasks = remember(tasks, monthStartMs, monthEndMs) {
        tasks.filter { it.toTimestampMs > monthStartMs && it.fromTimestampMs < monthEndMs }
    }

    val today = LocalDate.now(zoneId)
    val scrollState = rememberScrollState()
    val weekDayNames = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SlotBackgroundColor)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .border(1.dp, GridLineColor)
    ) {
        // Sticky weekday header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .background(SlotBackgroundColor)
        ) {
            weekDayNames.forEachIndexed { index, name ->
                val isLastCol = index == weekDayNames.lastIndex
                Box(
                    modifier = Modifier
                        .width(MonthDayColumnMinWidth)
                        .height(44.dp)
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
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelSmall,
                        color = RailInkColor.copy(alpha = 0.75f)
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(
                items = weeks,
                key = { week -> week.first().date.toString() }
            ) { week ->
                val isLastWeek = week === weeks.last()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .heightIn(min = 120.dp)
                        .horizontalScroll(scrollState)
                ) {
                    week.forEachIndexed { dayIndex, dayItem ->
                        val isLastCol = dayIndex == week.lastIndex
                        val day = dayItem.date
                        val dayStartMs = day.atStartOfDay(zoneId).toInstant().toEpochMilli()
                        val dayEndMs = day.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli()

                        val dayTasks = remember(monthTasks, dayStartMs, dayEndMs) {
                            monthTasks.filter { task ->
                                task.fromTimestampMs < dayEndMs && task.toTimestampMs > dayStartMs
                            }
                        }

                        val isToday = day == today
                        val isCurrentMonth = dayItem.inMonth

                        Column(
                            modifier = Modifier
                                .width(MonthDayColumnMinWidth)
                                .fillMaxHeight()
                                .background(
                                    if (!isCurrentMonth) Color(0xFFF7F5F3)
                                    else if (isToday) Color(0xFFF6ECE1)
                                    else SlotBackgroundColor
                                )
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
                                    if (!isLastWeek) {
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
                            // Day header row: date + today cup
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {


                                Box(
                                    modifier = Modifier

                                        .heightIn(min = 20.dp)
                                        .clickable {
                                            onEvent(CalendarUiEvent.OpenAddTaskSheet(day, 9))
                                        },
                                    contentAlignment = Alignment.TopStart
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add task",
                                        tint = PlaceholderInkColor.copy(alpha = 0.45f ),
                                        modifier = Modifier.padding(2.dp).size(18.dp).align(Alignment.CenterStart)

                                    )

                                }



                                if (isToday) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Coffee,
                                            contentDescription = null,
                                            tint = Color(0xFF4A2815),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = day.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF2C180C)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = day.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isCurrentMonth) RailInkColor else RailInkColor.copy(alpha = 0.45f)
                                    )
                                }
                            }

                            // Tasks in cell (compact)
                            dayTasks.forEach { task ->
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

                            // Add slot affordance for current-month days
                            /*
                            if (isCurrentMonth && !dayTasks.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = if (dayTasks.isEmpty()) 28.dp else 20.dp)
                                        .clickable {
                                            onEvent(CalendarUiEvent.OpenAddTaskSheet(day, 9))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = "Add task",
                                        tint = PlaceholderInkColor.copy(alpha = 0.45f),
                                        modifier = Modifier.size(14.dp)
                                    )

                                }
                            }
                            */

                        }
                    }
                }
            }
        }
    }
}






@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun CalendarMonthModeScreenPreview() {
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
        CalendarMonthModeScreen(
            uiState = previewState,
            onEvent = {},
            zoneId = zoneId
        )
    }
}


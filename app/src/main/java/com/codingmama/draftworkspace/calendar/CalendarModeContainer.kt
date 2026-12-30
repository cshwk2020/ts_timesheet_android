package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.app.error.AppErrorSource
import com.codingmama.draftworkspace.calendar.day.CalendarDayModeScreen
import com.codingmama.draftworkspace.calendar.inputform.TaskEditorBottomSheet
import com.codingmama.draftworkspace.calendar.month.CalendarMonthModeScreen
import com.codingmama.draftworkspace.calendar.week.CalendarWeekModeScreen
import com.codingmama.draftworkspace.calendar.year.*
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.tasks.*
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun CalendarModeContainer(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    onAppEvent: (AppUiEvent) -> Unit,
    viewModel: CalendarViewModel? = null,
    statsUiState: YearStatsUiState = YearStatsUiState(),
    onStatsFiltersChange: (YearStatsFilters) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val zoneId = ZoneId.systemDefault()
    val selectedDate: LocalDate = remember(uiState.selectedDate) {
        runCatching { LocalDate.parse(uiState.selectedDate.toString()) }
            .getOrElse { LocalDate.now() }
    }

    val taskTypesById = remember(uiState.taskTypes) {
        uiState.taskTypes.associateBy { it.id }
    }



    Surface(
        modifier = modifier,
        color = Color(0xFFF6F2EC)
    ) {
        when (uiState.selectedMode) {
            CalendarMode.DAY -> CalendarDayModeScreen(
                uiState = uiState,
                onEvent = onEvent,
                modifier = Modifier.fillMaxSize()
            )

            CalendarMode.WEEK -> CalendarWeekModeScreen(
                uiState = uiState,
                onEvent = onEvent,
                modifier = Modifier.fillMaxSize()
            )

            CalendarMode.MONTH -> CalendarMonthModeScreen(
                uiState = uiState,
                onEvent = onEvent,
                modifier = Modifier.fillMaxSize()
            )

            CalendarMode.YEAR -> CalendarYearModeScreen(
                statsUiState = statsUiState,
                taskTypes = uiState.taskTypes,
                onFiltersChange = onStatsFiltersChange,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    val activeDraft = uiState.taskSheetDraft
    if (activeDraft != null) {
        TaskEditorBottomSheet(
            draft = activeDraft,
            taskTypes = uiState.taskTypes,
            isSaving = uiState.isSavingTask,
            conflictError = uiState.conflictError,
            onEvent = { calendarEvent ->
                when (calendarEvent) {
                    CalendarUiEvent.DismissTaskSheet -> {
                        onEvent(CalendarUiEvent.DismissTaskSheet)
                        onAppEvent(AppUiEvent.ClearErrorBySource(AppErrorSource.CALENDAR))
                    }

                    is CalendarUiEvent.UpdateTaskDraft -> {
                        onEvent(calendarEvent)
                        if (uiState.conflictError != null) {
                            onEvent(CalendarUiEvent.ClearConflictError)
                        }
                    }

                    is CalendarUiEvent.RequestDeleteTask -> {
                        onEvent(calendarEvent)
                    }

                    CalendarUiEvent.ConfirmDeleteTask -> {
                        onEvent(CalendarUiEvent.ConfirmDeleteTask)
                    }

                    CalendarUiEvent.DismissDeleteDialog -> {
                        onEvent(CalendarUiEvent.DismissDeleteDialog)
                    }

                    CalendarUiEvent.ClearConflictError -> {
                        onEvent(CalendarUiEvent.ClearConflictError)
                    }

                    is CalendarUiEvent.OpenAddTaskSheet -> {
                        onEvent(calendarEvent)
                    }

                    is CalendarUiEvent.OpenEditTaskSheet -> {
                        onEvent(calendarEvent)
                    }

                    is CalendarUiEvent.ToggleTaskStatus -> {
                        onEvent(calendarEvent)
                    }

                    CalendarUiEvent.SubmitTaskDraft -> {
                        onEvent(CalendarUiEvent.SubmitTaskDraft)
                    }

                    // High-level task CRUD events not emitted from the editor directly
                    is CalendarUiEvent.SaveTask,
                    is CalendarUiEvent.DeleteTask,
                    is CalendarUiEvent.SelectDate,
                    is CalendarUiEvent.SelectMode,
                    CalendarUiEvent.OpenTaskTypes,
                    CalendarUiEvent.OpenSettings,
                    CalendarUiEvent.OpenAuthLogon,
                    CalendarUiEvent.Logout -> Unit
                }
            }
        )
    }
}





/* ============================================================
   Previews for CalendarModeContainer
   ============================================================ */

private fun previewTaskTypes(): List<TaskTypeOption> = listOf(
    TaskTypeOption(id = "t1", name = "Work", colorHex = "#6D4C41", isArchived = false),
    TaskTypeOption(id = "t2", name = "Study", colorHex = "#3F51B5", isArchived = false),
    TaskTypeOption(id = "t3", name = "Personal", colorHex = "#E91E63", isArchived = false)
)

private fun previewTasks(): List<TaskItem> {
    val today = java.time.LocalDate.of(2026, 12, 30)
    val zone = java.time.ZoneId.systemDefault()
    fun ms(day: java.time.LocalDate, hour: Int) =
        day.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    return listOf(
        TaskItem(
            id = "task-1",
            taskDetails = "Morning Standup & Coffee",
            taskTypeId = "t1",
            fromTimestampMs = ms(today, 9),
            toTimestampMs = ms(today, 10),
            status = TaskStatus.DONE,
            difficultyLevel = 2.0
        ),
        TaskItem(
            id = "task-2",
            taskDetails = "Review Auth Gate Code",
            taskTypeId = "t2",
            fromTimestampMs = ms(today, 10),
            toTimestampMs = ms(today, 11),
            status = TaskStatus.PLANNED,
            difficultyLevel = 4.0
        ),
        TaskItem(
            id = "task-3",
            taskDetails = "Write Migration Notes",
            taskTypeId = "t3",
            fromTimestampMs = ms(today, 14),
            toTimestampMs = ms(today, 15),
            status = TaskStatus.DONE,
            difficultyLevel = 1.0
        )
    )
}

private fun previewCalendarState(mode: CalendarMode): CalendarUiState =
    CalendarUiState(
        userId = "00000000-0000-0000-0000-000000000001",
        sessionEpoch = 1L,
        selectedDate = java.time.LocalDate.of(2026, 12, 30),
        selectedMode = mode,
        tasks = previewTasks(),
        taskTypes = previewTaskTypes(),
        conflictError = null,
        taskSheetDraft = null,
        pendingDeleteTaskId = null,
        isSavingTask = false
    )

private fun previewYearStats(): YearStatsUiState =
    YearStatsUiState(
        year = 2026,
        isLoading = false,
        isRefreshing = false,
        filters = YearStatsFilters(
            includeZeroDifficulty = true,
            allTaskTypes = true,
            taskTypeIds = emptyList()
        ),
        errorMessage = null,
        months = listOf(
            MonthStatItem(
                monthName = "December",
                monthNumber = 12,
                totalHours = 5.0,
                doneHours = 5.0,
                plannedHours = 0.0,
                completionRate = 1.0,
                avgHoursPerDay = 1.0,
                avgDifficulty = 1.0,
                weeks = listOf(
                    WeekStatItem(51, 1, 1.0, 1.0, 0.0, 1.0, 2.0),
                    WeekStatItem(52, 2, 2.0, 2.0, 0.0, 1.0, 0.0),
                    WeekStatItem(53, 2, 2.0, 2.0, 0.0, 1.0, 3.0)
                )
            ),
            MonthStatItem(
                monthName = "January",
                monthNumber = 1,
                totalHours = 0.0,
                doneHours = 0.0,
                plannedHours = 0.0,
                completionRate = 0.0,
                avgHoursPerDay = 0.0,
                avgDifficulty = 0.0,
                weeks = emptyList()
            )
        )
    )

@Preview(name = "Day Mode", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarModeContainerDayPreview() {
    MaterialTheme {
        CalendarModeContainer(
            uiState = previewCalendarState(CalendarMode.DAY),
            onEvent = {},
            onAppEvent = {},
            viewModel = null,
            statsUiState = previewYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Week Mode", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarModeContainerWeekPreview() {
    MaterialTheme {
        CalendarModeContainer(
            uiState = previewCalendarState(CalendarMode.WEEK),
            onEvent = {},
            onAppEvent = {},
            viewModel = null,
            statsUiState = previewYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Month Mode", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarModeContainerMonthPreview() {
    MaterialTheme {
        CalendarModeContainer(
            uiState = previewCalendarState(CalendarMode.MONTH),
            onEvent = {},
            onAppEvent = {},
            viewModel = null,
            statsUiState = previewYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Year Mode", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarModeContainerYearPreview() {
    MaterialTheme {
        CalendarModeContainer(
            uiState = previewCalendarState(CalendarMode.YEAR),
            onEvent = {},
            onAppEvent = {},
            viewModel = null,
            statsUiState = previewYearStats(),
            onStatsFiltersChange = {}
        )
    }
}


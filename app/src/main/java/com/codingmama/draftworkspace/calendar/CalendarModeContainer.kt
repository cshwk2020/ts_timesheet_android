package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.app.error.AppErrorSource
import com.codingmama.draftworkspace.calendar.day.CalendarDayModeScreen
import com.codingmama.draftworkspace.calendar.inputform.TaskEditorBottomSheet
import com.codingmama.draftworkspace.calendar.month.CalendarMonthModeScreen
import com.codingmama.draftworkspace.calendar.week.CalendarWeekModeScreen
import com.codingmama.draftworkspace.calendar.year.CalendarYearModeScreen
import com.codingmama.draftworkspace.calendar.year.YearStatsFilters
import com.codingmama.draftworkspace.calendar.year.YearStatsUiState
import com.codingmama.draftworkspace.common.CalendarMode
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
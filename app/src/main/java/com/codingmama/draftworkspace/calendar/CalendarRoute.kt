package com.codingmama.draftworkspace.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.*
import androidx.compose.ui.tooling.preview.Preview
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.calendar.year.*
import com.codingmama.draftworkspace.calendar.*
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.tasks.*
import java.time.LocalDate
import java.time.ZoneId


@Composable
fun CalendarRoute(
    userId: String,
    sessionEpoch: Long,
    viewModel: CalendarViewModel,
    onAppEvent: (AppUiEvent) -> Unit,
    statsUiState: YearStatsUiState = YearStatsUiState(),
    onStatsFiltersChange: (YearStatsFilters) -> Unit = {},
    modifier: Modifier = Modifier,
    errorBanner: (@Composable () -> Unit)? = null,
    content: (@Composable (CalendarUiState, (CalendarUiEvent) -> Unit, Modifier) -> Unit)? = null
) {
    LaunchedEffect(userId, sessionEpoch) {
        viewModel.bindSession(userId = userId, sessionEpoch = sessionEpoch)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarShellScreen(
        uiState = uiState,
        onEvent = { event ->
            when (event) {
                CalendarUiEvent.OpenTaskTypes -> onAppEvent(AppUiEvent.OpenTaskTypes)
                CalendarUiEvent.OpenSettings -> onAppEvent(AppUiEvent.OpenSettings)
                CalendarUiEvent.OpenAuthLogon -> onAppEvent(AppUiEvent.OpenAuthLogon)
                CalendarUiEvent.Logout -> onAppEvent(AppUiEvent.LogoutToDefaultUser)
                else -> viewModel.onEvent(event)
            }
        },
        statsUiState = statsUiState,
        onStatsFiltersChange = onStatsFiltersChange,
        modifier = modifier,
        content = content
    )
}




/* ============================================================
   Previews for CalendarRouteContent
   ============================================================ */

private fun previewRouteTaskTypes(): List<TaskTypeOption> = listOf(
    TaskTypeOption(id = "t1", name = "Work", colorHex = "#6D4C41", isArchived = false),
    TaskTypeOption(id = "t2", name = "Study", colorHex = "#3F51B5", isArchived = false),
    TaskTypeOption(id = "t3", name = "Personal", colorHex = "#E91E63", isArchived = false)
)

private fun previewRouteTasks(): List<TaskItem> {
    val date = LocalDate.of(2026, 12, 30)
    val zone = ZoneId.systemDefault()
    fun ms(hour: Int) = date.atTime(hour, 0).atZone(zone).toInstant().toEpochMilli()

    return listOf(
        TaskItem(
            id = "task-1",
            taskDetails = "Morning Standup & Coffee",
            taskTypeId = "t1",
            fromTimestampMs = ms(9),
            toTimestampMs = ms(10),
            status = TaskStatus.DONE,
            difficultyLevel = 2.0
        ),
        TaskItem(
            id = "task-2",
            taskDetails = "Review Auth Gate Code",
            taskTypeId = "t2",
            fromTimestampMs = ms(10),
            toTimestampMs = ms(11),
            status = TaskStatus.PLANNED,
            difficultyLevel = 4.0
        )
    )
}

private fun previewRouteUiState(mode: CalendarMode): CalendarUiState =
    CalendarUiState(
        userId = "00000000-0000-0000-0000-000000000001",
        sessionEpoch = 1L,
        selectedDate = LocalDate.of(2026, 12, 30),
        selectedMode = mode,
        tasks = previewRouteTasks(),
        taskTypes = previewRouteTaskTypes(),
        conflictError = null,
        taskSheetDraft = null,
        pendingDeleteTaskId = null,
        isSavingTask = false
    )

private fun previewRouteYearStats(): YearStatsUiState =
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
            )
        )
    )


@Preview(name = "Route — Day", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarRouteDayPreview() {
    MaterialTheme {
        CalendarRouteContent(
            uiState = previewRouteUiState(CalendarMode.DAY),
            onEvent = {},
            statsUiState = previewRouteYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Route — Week", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarRouteWeekPreview() {
    MaterialTheme {
        CalendarRouteContent(
            uiState = previewRouteUiState(CalendarMode.WEEK),
            onEvent = {},
            statsUiState = previewRouteYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Route — Month", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarRouteMonthPreview() {
    MaterialTheme {
        CalendarRouteContent(
            uiState = previewRouteUiState(CalendarMode.MONTH),
            onEvent = {},
            statsUiState = previewRouteYearStats(),
            onStatsFiltersChange = {}
        )
    }
}

@Preview(name = "Route — Year", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CalendarRouteYearPreview() {
    MaterialTheme {
        CalendarRouteContent(
            uiState = previewRouteUiState(CalendarMode.YEAR),
            onEvent = {},
            statsUiState = previewRouteYearStats(),
            onStatsFiltersChange = {}
        )
    }
}
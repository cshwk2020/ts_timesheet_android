package com.codingmama.draftworkspace.calendar

import com.codingmama.draftworkspace.common.CalendarMode
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskSheetDraft
import java.time.LocalDate

sealed interface CalendarUiEvent {

    // --- Date / mode navigation ---
    data class SelectDate(val date: LocalDate) : CalendarUiEvent
    data class SelectMode(val mode: CalendarMode) : CalendarUiEvent

    // --- Task CRUD (high level) ---
    data class SaveTask(val task: TaskItem) : CalendarUiEvent
    data class DeleteTask(val taskId: String) : CalendarUiEvent
    data class ToggleTaskStatus(val taskId: String) : CalendarUiEvent

    // --- Task editor bottom sheet / draft flow ---
    data class OpenAddTaskSheet(val date: LocalDate, val hour: Int) : CalendarUiEvent
    data class OpenEditTaskSheet(val taskId: String) : CalendarUiEvent
    data object DismissTaskSheet : CalendarUiEvent
    data class UpdateTaskDraft(val draft: TaskSheetDraft) : CalendarUiEvent
    data object SubmitTaskDraft : CalendarUiEvent

    // --- Delete confirmation dialog ---
    data class RequestDeleteTask(val taskId: String) : CalendarUiEvent
    data object ConfirmDeleteTask : CalendarUiEvent
    data object DismissDeleteDialog : CalendarUiEvent

    // --- Conflict error ---
    data object ClearConflictError : CalendarUiEvent

    // --- App-level navigation (routed to AppUiEvent in CalendarRoute) ---
    data object OpenTaskTypes : CalendarUiEvent
    data object OpenSettings : CalendarUiEvent
    data object OpenAuthLogon : CalendarUiEvent
    data object Logout : CalendarUiEvent
}
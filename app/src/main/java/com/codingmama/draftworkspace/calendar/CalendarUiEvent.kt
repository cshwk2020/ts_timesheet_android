package com.codingmama.draftworkspace.calendar

import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.common.CalendarMode
import java.time.LocalDate

sealed interface CalendarUiEvent {



    data class SelectDate(val date: LocalDate) : CalendarUiEvent
    data class SelectMode(val mode: CalendarMode) : CalendarUiEvent
    data class SaveTask(val task: TaskItem) : CalendarUiEvent
    data class DeleteTask(val taskId: String) : CalendarUiEvent

    data object ClearConflictError : CalendarUiEvent
    data object OpenTaskTypes : CalendarUiEvent
    data object OpenSettings : CalendarUiEvent
    data object OpenAuthLogon : CalendarUiEvent
    data object Logout : CalendarUiEvent
}
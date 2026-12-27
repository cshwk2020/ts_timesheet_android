package com.codingmama.draftworkspace.calendar

import com.codingmama.draftworkspace.common.CalendarMode
import com.codingmama.draftworkspace.tasks.*
import java.time.LocalDate

data class CalendarUiState(
    val userId: String = "",
    val sessionEpoch: Long = 0L,
    val selectedMode: CalendarMode = CalendarMode.DAY,
    val selectedDate: LocalDate = LocalDate.now(),
    val tasks: List<TaskItem> = emptyList(),
    val taskTypes: List<TaskTypeOption> = emptyList(),
    val isLoading: Boolean = false,
    val taskSheetDraft: TaskSheetDraft? = null,
    val pendingDeleteTaskId: String? = null,
    val isSavingTask: Boolean = false,
    val conflictError: String? = null
) {
    constructor(tasks: List<Any>) : this()
}


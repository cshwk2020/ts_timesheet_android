package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.tasks.DayUiEvent
import com.codingmama.draftworkspace.tasks.TaskItem
import com.codingmama.draftworkspace.tasks.TaskSheetDraft
import com.codingmama.draftworkspace.tasks.TaskStatus
import com.codingmama.draftworkspace.types.CalendarMode
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun CalendarModeContainer(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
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

    var sheetDraft by remember { mutableStateOf<TaskSheetDraft?>(null) }

    fun openForSlot(date: LocalDate, hour: Int) {
        val h = hour.coerceIn(0, 23)
        val startMs = date.atTime(h, 0).atZone(zoneId).toInstant().toEpochMilli()
        val endDate = if (h == 23) date.plusDays(1) else date
        val endMs = endDate.atTime((h + 1) % 24, 0).atZone(zoneId).toInstant().toEpochMilli()
        val defaultTypeId = uiState.taskTypes.firstOrNull { !it.isArchived }?.id.orEmpty()

        sheetDraft = TaskSheetDraft(
            editingTaskId = null,
            startTimestampMs = startMs,
            endTimestampMs = endMs,
            taskTypeId = defaultTypeId,
            isDone = startMs < System.currentTimeMillis(),
            difficultyLevel = 0.0,
            details = ""
        )
    }

    fun openForTask(task: TaskItem) {
        sheetDraft = TaskSheetDraft(
            editingTaskId = task.id,
            startTimestampMs = task.fromTimestampMs,
            endTimestampMs = task.toTimestampMs,
            taskTypeId = task.taskTypeId,
            isDone = task.status == TaskStatus.DONE,
            difficultyLevel = task.difficultyLevel ,
            details = task.taskDetails
        )
    }

    Surface(
        modifier = modifier,
        color = Color(0xFFF6F2EC)
    ) {
        when (uiState.selectedMode) {
            CalendarMode.DAY -> CalendarDayModeScreen(
                uiState = uiState,
                onEvent = onEvent,
                selectedDate = selectedDate,
                taskTypesById = taskTypesById,
                onOpenSlotEditor = { date, hour -> openForSlot(date, hour) },
                onOpenTaskEditor = { task -> openForTask(task) },
                modifier = Modifier.fillMaxSize()
            )

            CalendarMode.WEEK,
            CalendarMode.MONTH,
            CalendarMode.YEAR -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${uiState.selectedMode.name} view coming soon",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF2B1D12)
                )
            }
        }
    }

    val activeDraft = sheetDraft
    if (activeDraft != null) {
        TaskEditorBottomSheet(
            draft = activeDraft,
            taskTypes = uiState.taskTypes,
            conflictError = uiState.conflictError,
            isSaving = uiState.isSavingTask,

            onEvent = { dayEvent ->
                when (dayEvent) {
                    DayUiEvent.DismissTaskSheet -> sheetDraft = null
                    is DayUiEvent.UpdateTaskDraft -> sheetDraft = dayEvent.draft
                    is DayUiEvent.RequestDeleteTask -> {
                        onEvent(CalendarUiEvent.DeleteTask(dayEvent.taskId))
                        sheetDraft = null
                    }
                    DayUiEvent.ConfirmDeleteTask,
                    DayUiEvent.DismissDeleteDialog,
                    DayUiEvent.ClearConflictError -> Unit
                    is DayUiEvent.OpenAddTaskSheet -> {
                        openForSlot(selectedDate, dayEvent.hour)
                    }
                    is DayUiEvent.OpenEditTaskSheet -> {
                        // Check DayUiEvent.kt for the exact property name (often `taskId` or `id`):
                        // val target = uiState.tasks.firstOrNull { it.id == dayEvent.taskId }
                        // if (target != null) openForTask(target)
                        sheetDraft = activeDraft
                    }
                    is DayUiEvent.ToggleTaskStatus -> {
                        val target = uiState.tasks.firstOrNull { it.id == dayEvent.taskId }
                        if (target != null) {
                            val nextStatus = if (target.status == com.codingmama.draftworkspace.tasks.TaskStatus.DONE) {
                                com.codingmama.draftworkspace.tasks.TaskStatus.PLANNED
                            } else {
                                com.codingmama.draftworkspace.tasks.TaskStatus.DONE
                            }
                            onEvent(CalendarUiEvent.SaveTask(target.copy(status = nextStatus)))
                        }
                    }
                    DayUiEvent.SubmitTaskDraft -> {
                        val existing = uiState.tasks.firstOrNull { it.id == activeDraft.editingTaskId }
                        val item = (existing ?: TaskItem(
                            id = "",
                            taskDetails = "",
                            taskTypeId = activeDraft.taskTypeId,
                            fromTimestampMs = activeDraft.startTimestampMs,
                            toTimestampMs = activeDraft.endTimestampMs,
                            status = com.codingmama.draftworkspace.tasks.TaskStatus.PLANNED,
                            difficultyLevel = 0.0
                        )).copy(
                            taskDetails = activeDraft.details.trim(),
                            taskTypeId = activeDraft.taskTypeId,
                            fromTimestampMs = activeDraft.startTimestampMs,
                            toTimestampMs = activeDraft.endTimestampMs,
                            status = if (activeDraft.isDone) {
                                com.codingmama.draftworkspace.tasks.TaskStatus.DONE
                            } else {
                                com.codingmama.draftworkspace.tasks.TaskStatus.PLANNED
                            },
                            difficultyLevel = activeDraft.difficultyLevel
                        )
                        onEvent(CalendarUiEvent.SaveTask(item))
                        sheetDraft = null
                    }
                }
            }
        )
    }
}
package com.codingmama.draftworkspace.calendar

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.app.error.*
import com.codingmama.draftworkspace.tasks.*
import com.codingmama.draftworkspace.common.CalendarMode
import java.time.*


private val TaskSheetDraftSaver: Saver<TaskSheetDraft?, Any> = Saver(
    save = { draft ->
        if (draft == null) {
            null
        } else {
            listOf(
                draft.editingTaskId,
                draft.startTimestampMs,
                draft.endTimestampMs,
                draft.taskTypeId,
                draft.isDone,
                draft.difficultyLevel,
                draft.details
            )
        }
    },
    restore = { raw ->
        val list = raw as? List<*> ?: return@Saver null
        if (list.size < 7) return@Saver null
        TaskSheetDraft(
            editingTaskId = list[0] as? String,
            startTimestampMs = (list[1] as? Long) ?: 0L,
            endTimestampMs = (list[2] as? Long) ?: 0L,
            taskTypeId = (list[3] as? String).orEmpty(),
            isDone = (list[4] as? Boolean) ?: false,
            difficultyLevel = (list[5] as? Double) ?: 0.0,
            details = (list[6] as? String).orEmpty()
        )
    }
)

@Composable
fun CalendarModeContainer(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    onAppEvent: (AppUiEvent) -> Unit,
    viewModel: CalendarViewModel? = null,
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

    var sheetDraft by rememberSaveable(stateSaver = TaskSheetDraftSaver) {
        mutableStateOf<TaskSheetDraft?>(null)
    }

    fun closeTaskForm() {
        sheetDraft = null
    }

    // Authoritative outcome path when CalendarViewModel is passed in.
    if (viewModel != null) {
        LaunchedEffect(viewModel) {
            viewModel.saveResults.collect { result ->
                when (result) {
                    CalendarViewModel.SaveTaskResult.Success -> closeTaskForm()
                    is CalendarViewModel.SaveTaskResult.Conflict,
                    is CalendarViewModel.SaveTaskResult.Error -> Unit
                }
            }
        }
    }

    // Fallback path if CalendarModeContainer is ever invoked without viewModel.
    var pendingSaveTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(viewModel, uiState.isSavingTask, uiState.conflictError, pendingSaveTaskId) {
        if (viewModel != null) return@LaunchedEffect
        if (pendingSaveTaskId == null) return@LaunchedEffect
        if (!uiState.isSavingTask) {
            if (uiState.conflictError == null) {
                closeTaskForm()
            }
            pendingSaveTaskId = null
        }
    }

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
            difficultyLevel = task.difficultyLevel,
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
            isSaving = uiState.isSavingTask,
            conflictError = uiState.conflictError,
            onEvent = { dayEvent ->
                when (dayEvent) {
                    DayUiEvent.DismissTaskSheet -> {
                        closeTaskForm()
                        onAppEvent(AppUiEvent.ClearErrorBySource(AppErrorSource.CALENDAR))
                    }

                    is DayUiEvent.UpdateTaskDraft -> {
                        sheetDraft = dayEvent.draft
                        if (uiState.conflictError != null) {
                            onEvent(CalendarUiEvent.ClearConflictError)
                        }
                    }

                    is DayUiEvent.RequestDeleteTask -> {
                        onEvent(CalendarUiEvent.DeleteTask(dayEvent.taskId))
                        closeTaskForm()
                    }

                    DayUiEvent.ConfirmDeleteTask,
                    DayUiEvent.DismissDeleteDialog -> Unit

                    DayUiEvent.ClearConflictError -> {
                        onEvent(CalendarUiEvent.ClearConflictError)
                    }

                    is DayUiEvent.OpenAddTaskSheet -> {
                        openForSlot(selectedDate, dayEvent.hour)
                    }

                    is DayUiEvent.OpenEditTaskSheet -> {
                        sheetDraft = activeDraft
                    }

                    is DayUiEvent.ToggleTaskStatus -> {
                        val target = uiState.tasks.firstOrNull { it.id == dayEvent.taskId }
                        if (target != null) {
                            val nextStatus = if (target.status == TaskStatus.DONE) {
                                TaskStatus.PLANNED
                            } else {
                                TaskStatus.DONE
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
                            status = TaskStatus.PLANNED,
                            difficultyLevel = 0.0
                        )).copy(
                            taskDetails = activeDraft.details.trim(),
                            taskTypeId = activeDraft.taskTypeId,
                            fromTimestampMs = activeDraft.startTimestampMs,
                            toTimestampMs = activeDraft.endTimestampMs,
                            status = if (activeDraft.isDone) {
                                TaskStatus.DONE
                            } else {
                                TaskStatus.PLANNED
                            },
                            difficultyLevel = activeDraft.difficultyLevel
                        )

                        pendingSaveTaskId = item.id.ifBlank { "__new__" }
                        onEvent(CalendarUiEvent.SaveTask(item))
                    }
                }
            }
        )
    }
}


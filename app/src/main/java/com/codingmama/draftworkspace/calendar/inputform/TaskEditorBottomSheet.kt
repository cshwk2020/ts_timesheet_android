package com.codingmama.draftworkspace.calendar.inputform

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.dp
import com.codingmama.draftworkspace.calendar.CalendarUiEvent
import com.codingmama.draftworkspace.common.TimeTarget
import com.codingmama.draftworkspace.tasks.*
import com.codingmama.draftworkspace.common.*
import com.codingmama.draftworkspace.utils.*
import kotlinx.coroutines.*
import java.time.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorBottomSheet(
    draft: TaskSheetDraft,
    taskTypes: List<TaskTypeOption>,
    isSaving: Boolean,
    conflictError: String? = null,
    pendingDeleteTaskId: String? = null,
    onEvent: (CalendarUiEvent) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val zoneId = ZoneId.systemDefault()

    // Active types + preserve archived type if currently selected/editing
    val selectableTypes = remember(taskTypes, draft.taskTypeId) {
        taskTypes.filter { type ->
            !type.isArchived || type.id == draft.taskTypeId
        }
    }

    var typeMenuExpanded by remember(draft.editingTaskId) { mutableStateOf(false) }
    var activeTimeEditor by remember { mutableStateOf<TimeTarget?>(null) }

    // Open combo box dropdown automatically after sheet settles on new tasks
    LaunchedEffect(draft.editingTaskId, selectableTypes.size) {
        if (draft.editingTaskId == null && draft.taskTypeId.isBlank() && selectableTypes.isNotEmpty()) {
            delay(260L)
            typeMenuExpanded = true
        }
    }

    val selectedType = selectableTypes.firstOrNull { it.id == draft.taskTypeId }
    val startZdt = Instant.ofEpochMilli(draft.startTimestampMs).atZone(zoneId)
    val endZdt = Instant.ofEpochMilli(draft.endTimestampMs).atZone(zoneId)
    val isEditing = draft.editingTaskId != null

    ModalBottomSheet(
        onDismissRequest = { onEvent(CalendarUiEvent.DismissTaskSheet) },
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val isWide = maxWidth >= 720.dp

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp)
            ) {
                SheetConflictStrip(
                    message = conflictError,
                    onDismiss = { onEvent(CalendarUiEvent.ClearConflictError) }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "Edit Task" else "Add Task",
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (isEditing && draft.editingTaskId != null) {
                        IconButton(
                            onClick = { onEvent(CalendarUiEvent.RequestDeleteTask(draft.editingTaskId)) }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Delete Task",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(20.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1.15f),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            TimeRangeBlock(
                                startZdt = startZdt,
                                endZdt = endZdt,
                                startTimestampMs = draft.startTimestampMs,
                                endTimestampMs = draft.endTimestampMs,
                                zoneId = zoneId,
                                activeTimeEditor = activeTimeEditor,
                                onSelectEditor = { activeTimeEditor = it },
                                onApplyTime = { target, hour, minute ->
                                    val chosen = LocalTime.of(hour, minute)
                                    val updated = if (target == TimeTarget.START) {
                                        val newStart = replaceTimeOnTimestamp(draft.startTimestampMs, chosen, zoneId)
                                        val newEnd = if (draft.endTimestampMs <= newStart) {
                                            newStart + 3_600_000L
                                        } else {
                                            draft.endTimestampMs
                                        }
                                        draft.copy(startTimestampMs = newStart, endTimestampMs = newEnd)
                                    } else {
                                        val newEnd = replaceTimeOnTimestamp(draft.endTimestampMs, chosen, zoneId)
                                        draft.copy(endTimestampMs = newEnd)
                                    }
                                    onEvent(CalendarUiEvent.UpdateTaskDraft(updated))
                                    activeTimeEditor = null
                                }
                            )

                            TaskTypeComboBox(
                                selectedType = selectedType,
                                selectableTypes = selectableTypes,
                                expanded = typeMenuExpanded,
                                onExpandedChange = { typeMenuExpanded = it },
                                onSelectType = { typeId ->
                                    onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(taskTypeId = typeId)))
                                    typeMenuExpanded = false
                                }
                            )

                            StatusAndDifficultyRow(
                                isDone = draft.isDone,
                                difficultyLevel = draft.difficultyLevel,
                                onToggleDone = {
                                    onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(isDone = !draft.isDone)))
                                },
                                onDifficultyChange = { next ->
                                    onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(difficultyLevel = next)))
                                }
                            )
                        }

                        OutlinedTextField(
                            value = draft.details,
                            onValueChange = { onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(details = it))) },
                            label = { Text("Task Details") },
                            placeholder = { Text("Enter task details...") },
                            minLines = 5,
                            maxLines = 8,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 180.dp)
                        )
                    }
                } else {
                    TimeRangeBlock(
                        startZdt = startZdt,
                        endZdt = endZdt,
                        startTimestampMs = draft.startTimestampMs,
                        endTimestampMs = draft.endTimestampMs,
                        zoneId = zoneId,
                        activeTimeEditor = activeTimeEditor,
                        onSelectEditor = { activeTimeEditor = it },
                        onApplyTime = { target, hour, minute ->
                            val chosen = LocalTime.of(hour, minute)
                            val updated = if (target == TimeTarget.START) {
                                val newStart = replaceTimeOnTimestamp(draft.startTimestampMs, chosen, zoneId)
                                val newEnd = if (draft.endTimestampMs <= newStart) {
                                    newStart + 3_600_000L
                                } else {
                                    draft.endTimestampMs
                                }
                                draft.copy(startTimestampMs = newStart, endTimestampMs = newEnd)
                            } else {
                                val newEnd = replaceTimeOnTimestamp(draft.endTimestampMs, chosen, zoneId)
                                draft.copy(endTimestampMs = newEnd)
                            }
                            onEvent(CalendarUiEvent.UpdateTaskDraft(updated))
                            activeTimeEditor = null
                        }
                    )

                    TaskTypeComboBox(
                        selectedType = selectedType,
                        selectableTypes = selectableTypes,
                        expanded = typeMenuExpanded,
                        onExpandedChange = { typeMenuExpanded = it },
                        onSelectType = { typeId ->
                            onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(taskTypeId = typeId)))
                            typeMenuExpanded = false
                        }
                    )

                    StatusAndDifficultyRow(
                        isDone = draft.isDone,
                        difficultyLevel = draft.difficultyLevel,
                        onToggleDone = {
                            onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(isDone = !draft.isDone)))
                        },
                        onDifficultyChange = { next ->
                            onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(difficultyLevel = next)))
                        }
                    )

                    OutlinedTextField(
                        value = draft.details,
                        onValueChange = { onEvent(CalendarUiEvent.UpdateTaskDraft(draft.copy(details = it))) },
                        label = { Text("Task Details") },
                        placeholder = { Text("Enter task details...") },
                        minLines = 3,
                        maxLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { onEvent(CalendarUiEvent.SubmitTaskDraft) },
                        enabled = draft.details.isNotBlank() &&
                                draft.taskTypeId.isNotBlank() &&
                                draft.endTimestampMs > draft.startTimestampMs &&
                                !isSaving,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CoffeeDefault
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                isSaving -> "Saving..."
                                isEditing -> "Update"
                                else -> "Save"
                            }
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
            }
        }
    }

    if (pendingDeleteTaskId != null) {
        AlertDialog(
            onDismissRequest = { onEvent(CalendarUiEvent.DismissDeleteDialog) },
            title = { Text("Delete Task?") },
            text = { Text("Are you sure you want to delete this task? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { onEvent(CalendarUiEvent.ConfirmDeleteTask) }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { onEvent(CalendarUiEvent.DismissDeleteDialog) }) {
                    Text("Cancel")
                }
            }
        )
    }
}
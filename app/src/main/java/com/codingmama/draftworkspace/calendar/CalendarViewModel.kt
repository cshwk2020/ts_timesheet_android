package com.codingmama.draftworkspace.calendar

import androidx.lifecycle.*
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.app.error.AppBannerError
import com.codingmama.draftworkspace.app.error.AppErrorSource
import com.codingmama.draftworkspace.auth.SessionDefaults
import com.codingmama.draftworkspace.common.CalendarMode
import com.codingmama.draftworkspace.common.SessionDateKey
import com.codingmama.draftworkspace.tasks.*
import com.codingmama.draftworkspace.utils.checkTaskOverlap
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.time.*
import java.time.temporal.TemporalAdjusters
import java.util.UUID

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val taskTypeRepository: RoomTaskTypeRepository? = null,
    private val taskDao: TaskDao? = null,
    private val zoneId: ZoneId = ZoneId.systemDefault(),
    private val onAppEvent: ((AppUiEvent) -> Unit)? = null
) : ViewModel() {

    sealed interface SaveTaskResult {
        data object Success : SaveTaskResult
        data class Conflict(val message: String) : SaveTaskResult
        data class Error(val message: String) : SaveTaskResult
    }

    private val _uiState = MutableStateFlow(
        CalendarUiState(
            userId = SessionDefaults.DEFAULT_USER_ID,
            sessionEpoch = 1L
        )
    )
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    private val sessionKey = MutableStateFlow(
        SessionDateKey(
            userId = SessionDefaults.DEFAULT_USER_ID,
            sessionEpoch = 1L,
            date = LocalDate.now(zoneId),
            mode = CalendarMode.DAY
        )
    )

    private var typesJob: Job? = null
    private var tasksJob: Job? = null

    private val _saveResults = MutableSharedFlow<SaveTaskResult>(extraBufferCapacity = 1)
    val saveResults: SharedFlow<SaveTaskResult> = _saveResults.asSharedFlow()

    init {
        val dao = taskDao
        if (dao != null) {
            tasksJob = viewModelScope.launch {
                sessionKey
                    .flatMapLatest { key ->
                        if (key.userId.isBlank()) {
                            flowOf(emptyList())
                        } else {
                            val (rangeStart, rangeEnd) = rangeMillisFor(key.mode, key.date, zoneId)
                            dao.observeTasksInRange(
                                userId = key.userId,
                                rangeStart = rangeStart,
                                rangeEnd = rangeEnd
                            )
                        }
                    }
                    .catch { e ->
                        reportCalendarError("calendar_observe_tasks", e.message ?: "Failed to load tasks")
                        emit(emptyList())
                    }
                    .collect { entities ->
                        val key = sessionKey.value
                        val items = entities.map { it.toTaskItem() }
                        _uiState.update { state ->
                            if (state.userId == key.userId && state.sessionEpoch == key.sessionEpoch) {
                                state.copy(tasks = items)
                            } else {
                                state
                            }
                        }
                    }
            }
        }
    }

    private fun rangeMillisFor(mode: CalendarMode, date: LocalDate, zone: ZoneId): Pair<Long, Long> {
        val startDate: LocalDate
        val endExclusive: LocalDate

        when (mode) {
            CalendarMode.DAY -> {
                startDate = date
                endExclusive = date.plusDays(1)
            }
            CalendarMode.WEEK -> {
                val sunday = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY))
                startDate = sunday
                endExclusive = sunday.plusDays(7)
            }
            CalendarMode.MONTH -> {
                val first = date.withDayOfMonth(1)
                startDate = first
                endExclusive = first.plusMonths(1)
            }
            CalendarMode.YEAR -> {
                val jan1 = LocalDate.of(date.year, 1, 1)
                startDate = jan1
                endExclusive = LocalDate.of(date.year + 1, 1, 1)
            }
        }

        val start = startDate.atStartOfDay(zone).toInstant().toEpochMilli()
        val endInclusive = endExclusive.atStartOfDay(zone).toInstant().toEpochMilli() - 1L
        return start to endInclusive
    }

    fun bindSession(userId: String, sessionEpoch: Long) {
        val safeUserId = userId.ifBlank { SessionDefaults.DEFAULT_USER_ID }
        val safeEpoch = if (sessionEpoch <= 0L) 1L else sessionEpoch

        val current = _uiState.value
        val sameSession = current.userId == safeUserId && current.sessionEpoch == safeEpoch

        _uiState.update { state ->
            state.copy(
                userId = safeUserId,
                sessionEpoch = safeEpoch,
                tasks = if (sameSession) state.tasks else emptyList(),
                taskTypes = if (sameSession) state.taskTypes else emptyList(),
                conflictError = null,
                taskSheetDraft = if (sameSession) state.taskSheetDraft else null,
                pendingDeleteTaskId = if (sameSession) state.pendingDeleteTaskId else null
            )
        }

        sessionKey.update {
            it.copy(
                userId = safeUserId,
                sessionEpoch = safeEpoch,
                date = current.selectedDate,
                mode = current.selectedMode
            )
        }

        if (!sameSession || typesJob == null) {
            observeTypesForSession(safeUserId, safeEpoch)
        }
    }

    fun selectDate(date: LocalDate) {
        sessionKey.update { it.copy(date = date) }
    }

    private fun observeTypesForSession(userId: String, sessionEpoch: Long) {
        val repo = taskTypeRepository ?: return
        val safeUserId = userId.ifBlank { SessionDefaults.DEFAULT_USER_ID }
        typesJob?.cancel()
        typesJob = viewModelScope.launch {
            repo.observeTaskTypes(userId = safeUserId, includeDeleted = true)
                .catch { e ->
                    reportCalendarError("calendar_observe_types", e.message ?: "Failed to load task types")
                    emit(emptyList())
                }
                .collect { types ->
                    _uiState.update { state ->
                        if (state.userId == safeUserId && state.sessionEpoch == sessionEpoch) {
                            state.copy(taskTypes = types.map { it.toTaskTypeOption() })
                        } else {
                            state
                        }
                    }
                }
        }
    }

    fun onEvent(event: CalendarUiEvent) {
        when (event) {
            is CalendarUiEvent.SelectDate -> {
                selectDate(event.date)
                _uiState.update { it.copy(selectedDate = event.date) }
            }

            is CalendarUiEvent.SelectMode -> {
                _uiState.update { it.copy(selectedMode = event.mode) }
                sessionKey.update { it.copy(mode = event.mode) }
            }

            is CalendarUiEvent.OpenAddTaskSheet -> {
                val date = event.date
                val hour = event.hour.coerceIn(0, 23)
                val startMs = date.atTime(hour, 0).atZone(zoneId).toInstant().toEpochMilli()
                val endDate = if (hour == 23) date.plusDays(1) else date
                val endMs = endDate.atTime((hour + 1) % 24, 0).atZone(zoneId).toInstant().toEpochMilli()
                val defaultTypeId = _uiState.value.taskTypes.firstOrNull { !it.isArchived }?.id.orEmpty()

                _uiState.update {
                    it.copy(
                        taskSheetDraft = TaskSheetDraft(
                            editingTaskId = null,
                            startTimestampMs = startMs,
                            endTimestampMs = endMs,
                            taskTypeId = defaultTypeId,
                            isDone = startMs < System.currentTimeMillis(),
                            difficultyLevel = 0.0,
                            details = ""
                        ),
                        conflictError = null
                    )
                }
            }

            is CalendarUiEvent.OpenEditTaskSheet -> {
                val task = _uiState.value.tasks.firstOrNull { it.id == event.taskId }
                if (task != null) {
                    _uiState.update {
                        it.copy(
                            taskSheetDraft = TaskSheetDraft(
                                editingTaskId = task.id,
                                startTimestampMs = task.fromTimestampMs,
                                endTimestampMs = task.toTimestampMs,
                                taskTypeId = task.taskTypeId,
                                isDone = task.status == TaskStatus.DONE,
                                difficultyLevel = task.difficultyLevel,
                                details = task.taskDetails
                            ),
                            conflictError = null
                        )
                    }
                }
            }

            CalendarUiEvent.DismissTaskSheet ->
                _uiState.update { it.copy(taskSheetDraft = null, conflictError = null) }

            is CalendarUiEvent.UpdateTaskDraft ->
                _uiState.update { it.copy(taskSheetDraft = event.draft) }

            CalendarUiEvent.SubmitTaskDraft -> {
                val draft = _uiState.value.taskSheetDraft ?: return
                val existing = _uiState.value.tasks.firstOrNull { it.id == draft.editingTaskId }
                val item = (existing ?: TaskItem(
                    id = "",
                    taskDetails = "",
                    taskTypeId = draft.taskTypeId,
                    fromTimestampMs = draft.startTimestampMs,
                    toTimestampMs = draft.endTimestampMs,
                    status = TaskStatus.PLANNED,
                    difficultyLevel = 0.0
                )).copy(
                    taskDetails = draft.details.trim(),
                    taskTypeId = draft.taskTypeId,
                    fromTimestampMs = draft.startTimestampMs,
                    toTimestampMs = draft.endTimestampMs,
                    status = if (draft.isDone) TaskStatus.DONE else TaskStatus.PLANNED,
                    difficultyLevel = draft.difficultyLevel
                )
                onEvent(CalendarUiEvent.SaveTask(item))
            }

            is CalendarUiEvent.ToggleTaskStatus -> {
                val task = _uiState.value.tasks.firstOrNull { it.id == event.taskId }
                if (task != null) {
                    val nextStatus = if (task.status == TaskStatus.DONE) TaskStatus.PLANNED else TaskStatus.DONE
                    onEvent(CalendarUiEvent.SaveTask(task.copy(status = nextStatus)))
                }
            }

            is CalendarUiEvent.SaveTask -> {
                val dao = taskDao
                val userId = _uiState.value.userId.ifBlank { SessionDefaults.DEFAULT_USER_ID }
                val isEditing = event.task.id.isNotBlank()
                val taskToSave = if (isEditing) {
                    event.task
                } else {
                    event.task.copy(id = UUID.randomUUID().toString())
                }

                val overlap = checkTaskOverlap(
                    startMs = taskToSave.fromTimestampMs,
                    endMs = taskToSave.toTimestampMs,
                    allTasks = _uiState.value.tasks,
                    editingTaskId = if (isEditing) taskToSave.id else null,
                    zoneId = zoneId
                )

                if (overlap.hasOverlap) {
                    val conflictDetails = overlap.conflictingTask?.taskDetails?.takeIf { it.isNotBlank() }
                        ?: "another task"
                    val message = "Time slot overlaps with $conflictDetails"
                    _uiState.update {
                        it.copy(
                            conflictError = message,
                            isSavingTask = false
                        )
                    }
                    _saveResults.tryEmit(SaveTaskResult.Conflict(message))
                    return
                }

                if (dao == null || userId.isBlank()) {
                    _uiState.update { it.copy(conflictError = null, isSavingTask = false, taskSheetDraft = null) }
                    upsertTaskInState(taskToSave)
                    _saveResults.tryEmit(SaveTaskResult.Success)
                    return
                }

                viewModelScope.launch {
                    _uiState.update { it.copy(isSavingTask = true, conflictError = null) }
                    onAppEvent?.invoke(AppUiEvent.ClearErrorBySource(AppErrorSource.CALENDAR))
                    try {
                        dao.upsertTask(taskToSave.toEntity(userId = userId))
                        _uiState.update { it.copy(taskSheetDraft = null) }
                        _saveResults.tryEmit(SaveTaskResult.Success)
                    } catch (e: Exception) {
                        val message = e.message ?: "Failed to save task"
                        reportCalendarError("calendar_save_task", message)
                        _saveResults.tryEmit(SaveTaskResult.Error(message))
                    } finally {
                        _uiState.update { it.copy(isSavingTask = false) }
                    }
                }
            }

            is CalendarUiEvent.RequestDeleteTask ->
                _uiState.update { it.copy(pendingDeleteTaskId = event.taskId) }

            CalendarUiEvent.ConfirmDeleteTask -> {
                val id = _uiState.value.pendingDeleteTaskId ?: return
                onEvent(CalendarUiEvent.DeleteTask(id))
                _uiState.update { it.copy(pendingDeleteTaskId = null) }
            }

            CalendarUiEvent.DismissDeleteDialog ->
                _uiState.update { it.copy(pendingDeleteTaskId = null) }

            is CalendarUiEvent.DeleteTask -> {
                val dao = taskDao
                val userId = _uiState.value.userId.ifBlank { SessionDefaults.DEFAULT_USER_ID }
                if (dao == null || userId.isBlank()) {
                    _uiState.update { state ->
                        state.copy(
                            tasks = state.tasks.filterNot { it.id == event.taskId },
                            taskSheetDraft = null
                        )
                    }
                    return
                }

                viewModelScope.launch {
                    _uiState.update { it.copy(isSavingTask = true, conflictError = null) }
                    onAppEvent?.invoke(AppUiEvent.ClearErrorBySource(AppErrorSource.CALENDAR))
                    try {
                        dao.softDeleteTask(
                            userId = userId,
                            taskId = event.taskId,
                            deletedAt = System.currentTimeMillis()
                        )
                        _uiState.update { it.copy(taskSheetDraft = null) }
                    } catch (e: Exception) {
                        reportCalendarError("calendar_delete_task", e.message ?: "Failed to delete task")
                    } finally {
                        _uiState.update { it.copy(isSavingTask = false) }
                    }
                }
            }

            CalendarUiEvent.ClearConflictError -> {
                _uiState.update { it.copy(conflictError = null) }
            }

            CalendarUiEvent.OpenTaskTypes,
            CalendarUiEvent.OpenSettings,
            CalendarUiEvent.OpenAuthLogon,
            CalendarUiEvent.Logout -> Unit
        }
    }

    private fun reportCalendarError(id: String, message: String) {
        onAppEvent?.invoke(
            AppUiEvent.ReportError(
                AppBannerError(
                    id = id,
                    source = AppErrorSource.CALENDAR,
                    message = message
                )
            )
        )
    }

    private fun upsertTaskInState(saved: TaskItem) {
        _uiState.update { state ->
            val updated = state.tasks.filterNot { it.id == saved.id } + saved
            state.copy(tasks = updated)
        }
    }

    private fun TaskTypeUiModel.toTaskTypeOption(): TaskTypeOption =
        TaskTypeOption(
            id = id,
            name = name,
            colorHex = color,
            isArchived = deletedAt != null
        )
}
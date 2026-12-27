package com.codingmama.draftworkspace.tasks
import com.codingmama.draftworkspace.sync.SyncStatus
import java.time.*

data class TaskItem(
    val id: String,
    val taskDetails: String,
    val taskTypeId: String,
    val fromTimestampMs: Long,
    val toTimestampMs: Long,
    val status: TaskStatus,
    val difficultyLevel: Double = 0.0,
    val syncStatus: SyncStatus = SyncStatus.IDLE
)


fun TaskItem.toEntity(userId: String): TaskEntity = TaskEntity(
    id = id,
    userId = userId,
    taskTypeId = taskTypeId,
    fromDateTime = Instant.ofEpochMilli(fromTimestampMs)
        .atZone(ZoneOffset.UTC)
        .toString(),
    toDateTime = Instant.ofEpochMilli(toTimestampMs)
        .atZone(ZoneOffset.UTC)
        .toString(),
    fromTimestamp = fromTimestampMs,
    toTimestamp = toTimestampMs,
    taskDetails = taskDetails,
    difficultyLevel = difficultyLevel,
    status = status,
    deletedAt = null
)


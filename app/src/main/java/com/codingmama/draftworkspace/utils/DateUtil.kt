package com.codingmama.draftworkspace.utils

import com.codingmama.draftworkspace.tasks.OverlapResult
import com.codingmama.draftworkspace.tasks.TaskItem
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId


fun LocalDate.toEpochStartMs(zoneId: ZoneId = ZoneId.systemDefault()): Long =
    atStartOfDay(zoneId).toInstant().toEpochMilli()

fun Long.toLocalDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(this).atZone(zoneId).toLocalDate()


fun checkTaskOverlap(
    startMs: Long,
    endMs: Long,
    allTasks: List<TaskItem>,
    editingTaskId: String? = null,
    zoneId: ZoneId = ZoneId.systemDefault()
): OverlapResult {
    val targetDate = Instant.ofEpochMilli(startMs).atZone(zoneId).toLocalDate()
    val dayStartMs = targetDate.atStartOfDay(zoneId).toInstant().toEpochMilli()
    val dayEndMs = targetDate.plusDays(1).atStartOfDay(zoneId).toInstant().toEpochMilli() - 1L

    val tasksToCheck = allTasks.filter { task ->
        if (editingTaskId != null && task.id == editingTaskId) return@filter false
        task.fromTimestampMs <= dayEndMs && task.toTimestampMs >= dayStartMs
    }

    val conflict = tasksToCheck.firstOrNull { existing ->
        startMs < existing.toTimestampMs && endMs > existing.fromTimestampMs
    }

    return if (conflict != null) {
        OverlapResult(hasOverlap = true, conflictingTask = conflict)
    } else {
        OverlapResult(hasOverlap = false)
    }
}




fun computeOverlapMinutes(
    taskStartMs: Long,
    taskEndMs: Long,
    cellStartMs: Long,
    cellEndMs: Long
): Int {
    val overlapStart = maxOf(taskStartMs, cellStartMs)
    val overlapEnd = minOf(taskEndMs, cellEndMs)
    return ((overlapEnd - overlapStart).coerceAtLeast(0L) / 60_000L).toInt()
}

fun findTaskConflict(
    startMs: Long,
    endMs: Long,
    tasks: List<TaskItem>,
    excludeTaskId: String? = null
): TaskItem? = tasks.firstOrNull { task ->
    task.id != excludeTaskId &&
            startMs < task.toTimestampMs &&
            endMs > task.fromTimestampMs
}

fun formatTimeHHmm(timestampMs: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
    val t = Instant.ofEpochMilli(timestampMs).atZone(zoneId).toLocalTime()
    return "%02d:%02d".format(t.hour, t.minute)
}

fun replaceTimeOnTimestamp(
    timestampMs: Long,
    newTime: LocalTime,
    zoneId: ZoneId = ZoneId.systemDefault()
): Long {
    val zdt = Instant.ofEpochMilli(timestampMs).atZone(zoneId)
    return zdt.withHour(newTime.hour).withMinute(newTime.minute).withSecond(0).withNano(0)
        .toInstant().toEpochMilli()
}

fun replaceDateOnTimestamp(
    timestampMs: Long,
    newDate: LocalDate,
    zoneId: ZoneId = ZoneId.systemDefault()
): Long {
    val zdt = Instant.ofEpochMilli(timestampMs).atZone(zoneId)
    return zdt.withYear(newDate.year).withMonth(newDate.monthValue).withDayOfMonth(newDate.dayOfMonth)
        .toInstant().toEpochMilli()
}
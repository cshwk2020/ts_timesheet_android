package com.codingmama.draftworkspace.tasks

data class TaskSheetDraft(
    val editingTaskId: String? = null,
    val details: String = "",
    val taskTypeId: String = "",
    val startTimestampMs: Long = 0L,
    val endTimestampMs: Long = 0L,
    val isDone: Boolean = false,
    val difficultyLevel: Double = 0.0
)

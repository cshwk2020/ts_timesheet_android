package com.codingmama.draftworkspace.tasks

data class OverlapResult(
    val hasOverlap: Boolean,
    val conflictingTask: TaskItem? = null
)
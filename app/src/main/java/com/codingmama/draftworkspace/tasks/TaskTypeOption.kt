package com.codingmama.draftworkspace.tasks

data class TaskTypeOption(
    val id: String,
    val name: String,
    val colorHex: String? = null,
    val isArchived: Boolean = false
)


package com.codingmama.draftworkspace.tasks

data class TaskTypeUiModel(
    val id: String,
    val userId: String,
    val name: String,
    val color: String?,
    val deletedAt: Long?
) {
    val isDeleted: Boolean get() = deletedAt != null
}
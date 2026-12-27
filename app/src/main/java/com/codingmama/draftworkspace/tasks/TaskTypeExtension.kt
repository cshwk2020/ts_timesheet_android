package com.codingmama.draftworkspace.tasks

fun TaskTypeEntity.toUiModel(): TaskTypeUiModel = TaskTypeUiModel(
    id = id,
    userId = userId,
    name = name,
    color = color,
    deletedAt = deletedAt
)



fun Long.toHexColor(): String =
    String.format("#%06X", this and 0x00FFFFFFL)
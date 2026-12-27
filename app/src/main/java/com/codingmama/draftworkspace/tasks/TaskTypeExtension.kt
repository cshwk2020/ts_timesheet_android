package com.codingmama.draftworkspace.tasks

fun TaskTypeEntity.toUiModel(): TaskTypeUiModel = TaskTypeUiModel(
    id = id,
    userId = userId,
    name = name,
    color = color,
    deletedAt = deletedAt
)

 fun Long.toHexColor(): String =
    String.format("#%08X", this and 0xFFFFFFFFL)

fun parseHexColorOrNull(hex: String?): Long? {
    if (hex.isNullOrBlank()) return null
    val cleaned = hex.removePrefix("#")
    val parsed = cleaned.toLongOrNull(16) ?: return null
    return when (cleaned.length) {
        6 -> 0xFF000000L or parsed
        8 -> parsed
        else -> null
    }
}

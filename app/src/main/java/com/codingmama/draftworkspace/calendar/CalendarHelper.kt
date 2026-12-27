package com.codingmama.draftworkspace.calendar

import androidx.compose.ui.graphics.Color
import com.codingmama.draftworkspace.tasks.TaskTypeOption

fun extractTaskTypeColor(taskType: TaskTypeOption?): Color? {
    val raw = taskType?.colorHex ?: return null
    return parseCssOrHexColorOrNull(raw)
}

private fun parseCssOrHexColorOrNull(raw: String): Color? {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return null

    if (trimmed.startsWith("#")) {
        val hex = trimmed.removePrefix("#")
        return when (hex.length) {
            3 -> {
                val r = hex[0].toString().repeat(2).toIntOrNull(16) ?: return null
                val g = hex[1].toString().repeat(2).toIntOrNull(16) ?: return null
                val b = hex[2].toString().repeat(2).toIntOrNull(16) ?: return null
                Color(r, g, b)
            }
            4 -> {
                val a = hex[0].toString().repeat(2).toIntOrNull(16) ?: return null
                val r = hex[1].toString().repeat(2).toIntOrNull(16) ?: return null
                val g = hex[2].toString().repeat(2).toIntOrNull(16) ?: return null
                val b = hex[3].toString().repeat(2).toIntOrNull(16) ?: return null
                Color(r, g, b, a)
            }
            6, 8 -> parseHexColorArgbOrNull(trimmed)?.let { Color(it) }
            else -> null
        }
    }

    val rgbMatch = Regex("""^rgba?\(\s*([+-]?\d*\.?\d+)\s*,\s*([+-]?\d*\.?\d+)\s*,\s*([+-]?\d*\.?\d+)""")
        .find(trimmed) ?: return null
    val r = rgbMatch.groupValues[1].toFloatOrNull()?.coerceIn(0f, 255f)?.div(255f) ?: return null
    val g = rgbMatch.groupValues[2].toFloatOrNull()?.coerceIn(0f, 255f)?.div(255f) ?: return null
    val b = rgbMatch.groupValues[3].toFloatOrNull()?.coerceIn(0f, 255f)?.div(255f) ?: return null
    return Color(r, g, b)
}

fun parseHexColorArgbOrNull(raw: String?): Long? {
    val cleaned = raw?.trim()?.removePrefix("#") ?: return null
    val argb = when (cleaned.length) {
        6 -> cleaned.toLongOrNull(16)?.let { 0xFF000000L or it }
        8 -> cleaned.toLongOrNull(16)
        else -> null
    } ?: return null
    return argb and 0xFFFFFFFFL
}
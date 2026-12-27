package com.codingmama.draftworkspace.tasks

object TaskTypePalette {
    val swatches: List<Long> = listOf(
        0xFF2196F3, // Blue
        0xFF9C27B0, // Purple
        0xFFFF9800, // Amber
        0xFF4CAF50, // Green
        0xFFE91E63, // Rose
        0xFF009688, // Teal
        0xFF607D8B  // Slate
    )

    fun first(): Long = swatches.first()
}
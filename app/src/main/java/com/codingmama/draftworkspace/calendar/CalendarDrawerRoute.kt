package com.codingmama.draftworkspace.calendar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Label
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

enum class CalendarDrawerRoute(
    val label: String,
    val icon: ImageVector
) {
    TASK_TYPES("Task Types", Icons.Outlined.Label),
    SETTINGS("Settings", Icons.Outlined.Settings)
}


package com.codingmama.draftworkspace.calendar

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.ViewWeek
import androidx.compose.ui.graphics.vector.ImageVector
import com.codingmama.draftworkspace.common.CalendarMode


fun CalendarMode.label(): String = when (this) {
    CalendarMode.DAY -> "Day"
    CalendarMode.WEEK -> "Week"
    CalendarMode.MONTH -> "Month"
    CalendarMode.YEAR -> "Year"
}

fun CalendarMode.icon(): ImageVector = when (this) {
    CalendarMode.DAY -> Icons.Outlined.CalendarToday
    CalendarMode.WEEK -> Icons.Outlined.ViewWeek
    CalendarMode.MONTH -> Icons.Outlined.CalendarMonth
    CalendarMode.YEAR -> Icons.Outlined.DateRange
}
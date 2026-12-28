package com.codingmama.draftworkspace.calendar.year

data class WeekStatItem(
    val weekNumber: Int,
    val daysActive: Int,
    val totalHours: Double,
    val doneHours: Double,
    val plannedHours: Double,
    val completionRate: Double,
    val avgDifficulty: Double
)

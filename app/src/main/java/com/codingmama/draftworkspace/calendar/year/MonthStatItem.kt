package com.codingmama.draftworkspace.calendar.year

data class MonthStatItem(
    val monthName: String,
    val monthNumber: Int,
    val totalHours: Double,
    val doneHours: Double,
    val plannedHours: Double,
    val completionRate: Double,
    val avgHoursPerDay: Double,
    val avgDifficulty: Double,
    val weeks: List<WeekStatItem>
)

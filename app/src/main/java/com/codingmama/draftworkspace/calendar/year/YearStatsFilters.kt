package com.codingmama.draftworkspace.calendar.year

data class YearStatsFilters(
    val includeZeroDifficulty: Boolean = true,
    val allTaskTypes: Boolean = true,
    val taskTypeIds: List<String> = emptyList()
)


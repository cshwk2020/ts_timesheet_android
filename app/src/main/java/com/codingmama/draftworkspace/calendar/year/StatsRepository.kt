package com.codingmama.draftworkspace.calendar.year

import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun observeYearStats(
        userId: String,
        year: Int,
        includeZeroDifficulty: Boolean,
        taskTypeIds: List<String>
    ): Flow<List<MonthStatItem>>
}
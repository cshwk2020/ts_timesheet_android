package com.codingmama.draftworkspace.calendar.year

data class YearStatsUiState(
    val year: Int = java.time.LocalDate.now().year,
    val months: List<MonthStatItem> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val filters: YearStatsFilters = YearStatsFilters(),
    val errorMessage: String? = null
)


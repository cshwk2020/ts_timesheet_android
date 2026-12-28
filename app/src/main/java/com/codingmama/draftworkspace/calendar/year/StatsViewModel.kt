package com.codingmama.draftworkspace.calendar.year


import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate


@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModel(
    private val repository: StatsRepository
) : ViewModel() {

    private val userIdFlow = MutableStateFlow("")
    private val yearFlow = MutableStateFlow(LocalDate.now().year)
    private val filtersFlow = MutableStateFlow(YearStatsFilters())

    private val statsFlow: StateFlow<List<MonthStatItem>> = combine(
        userIdFlow, yearFlow, filtersFlow
    ) { userId, year, filters ->
        Triple(userId, year, filters)
    }.flatMapLatest { (userId, year, filters) ->
        if (userId.isBlank()) {
            flowOf(emptyList())
        } else {
            repository.observeYearStats(
                userId = userId,
                year = year,
                includeZeroDifficulty = filters.includeZeroDifficulty,
                taskTypeIds = if (filters.allTaskTypes) emptyList() else filters.taskTypeIds
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList()
    )

    val uiState: StateFlow<YearStatsUiState> = combine(
        yearFlow,
        filtersFlow,
        statsFlow
    ) { year, filters, stats ->
        YearStatsUiState(
            year = year,
            months = stats,
            filters = filters,
            isLoading = false,
            isRefreshing = false
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        YearStatsUiState()
    )

    fun bind(userId: String, year: Int) {
        if (userIdFlow.value != userId) userIdFlow.value = userId
        if (yearFlow.value != year) yearFlow.value = year
    }

    fun updateFilters(filters: YearStatsFilters) {
        filtersFlow.value = filters
    }

    class Factory(private val repository: StatsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return StatsViewModel(repository) as T
        }
    }
}
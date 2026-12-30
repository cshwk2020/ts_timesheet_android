package com.codingmama.draftworkspace.calendar

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.codingmama.draftworkspace.calendar.year.*

@Composable
fun CalendarRouteContent(
    uiState: CalendarUiState,
    onEvent: (CalendarUiEvent) -> Unit,
    statsUiState: YearStatsUiState = YearStatsUiState(),
    onStatsFiltersChange: (YearStatsFilters) -> Unit = {},
    modifier: Modifier = Modifier,
    errorBanner: (@Composable () -> Unit)? = null,
    content: (@Composable (CalendarUiState, (CalendarUiEvent) -> Unit, Modifier) -> Unit)? = null
) {
    CalendarShellScreen(
        uiState = uiState,
        onEvent = onEvent,
        statsUiState = statsUiState,
        onStatsFiltersChange = onStatsFiltersChange,
        modifier = modifier,
        content = content
    )
}
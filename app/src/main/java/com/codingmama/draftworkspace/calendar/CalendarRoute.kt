package com.codingmama.draftworkspace.calendar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codingmama.draftworkspace.app.AppUiEvent
import com.codingmama.draftworkspace.calendar.year.YearStatsFilters
import com.codingmama.draftworkspace.calendar.year.YearStatsUiState

@Composable
fun CalendarRoute(
    userId: String,
    sessionEpoch: Long,
    viewModel: CalendarViewModel,
    onAppEvent: (AppUiEvent) -> Unit,
    statsUiState: YearStatsUiState = YearStatsUiState(),
    onStatsFiltersChange: (YearStatsFilters) -> Unit = {},
    modifier: Modifier = Modifier,
    errorBanner: (@Composable () -> Unit)? = null,
    content: (@Composable (CalendarUiState, (CalendarUiEvent) -> Unit, Modifier) -> Unit)? = null
) {
    LaunchedEffect(userId, sessionEpoch) {
        viewModel.bindSession(userId = userId, sessionEpoch = sessionEpoch)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CalendarShellScreen(
        uiState = uiState,
        onEvent = { event ->
            when (event) {
                CalendarUiEvent.OpenTaskTypes -> onAppEvent(AppUiEvent.OpenTaskTypes)
                CalendarUiEvent.OpenSettings -> onAppEvent(AppUiEvent.OpenSettings)
                CalendarUiEvent.OpenAuthLogon -> onAppEvent(AppUiEvent.OpenAuthLogon)
                CalendarUiEvent.Logout -> onAppEvent(AppUiEvent.LogoutToDefaultUser)
                else -> viewModel.onEvent(event)
            }
        },
        statsUiState = statsUiState,
        onStatsFiltersChange = onStatsFiltersChange,
        modifier = modifier,
        content = content
    )
}
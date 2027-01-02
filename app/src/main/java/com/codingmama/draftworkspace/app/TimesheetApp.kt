package com.codingmama.draftworkspace.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.codingmama.draftworkspace.app.error.*
import com.codingmama.draftworkspace.auth.AuthGateScreen
import com.codingmama.draftworkspace.auth.AuthViewModel
import com.codingmama.draftworkspace.auth.SessionDefaults
import com.codingmama.draftworkspace.auth.SessionViewModel
import com.codingmama.draftworkspace.calendar.*
import com.codingmama.draftworkspace.calendar.year.RoomStatsRepository
import com.codingmama.draftworkspace.calendar.year.StatsViewModel
import com.codingmama.draftworkspace.db.*
import com.codingmama.draftworkspace.settings.SettingsScreen
import com.codingmama.draftworkspace.tasks.*

@Composable
fun TimesheetApp(
    db: TimesheetDatabase,
    sessionViewModel: SessionViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    val authState by authViewModel.state.collectAsStateWithLifecycle()

    var activeScreen by rememberSaveable { mutableStateOf(AppScreen.AUTH_LOGON) }
    var bannerErrors by remember {
        mutableStateOf<Map<AppErrorSource, AppBannerError>>(emptyMap())
    }

    val effectiveUserId = authState.user?.userId?.takeIf { it.isNotBlank() }
        ?: session.userId.ifBlank { SessionDefaults.DEFAULT_USER_ID }
    val effectiveSessionEpoch = session.sessionEpoch.toLong().takeIf { it > 0L } ?: 1L

    LaunchedEffect(authState.isAuthenticated, authState.isLoading, authState.user) {
        activeScreen = if (authState.isAuthenticated && authState.user != null) {
            AppScreen.CALENDAR
        } else {
            AppScreen.AUTH_LOGON
        }
    }

    LaunchedEffect(session.userId, session.sessionEpoch) {
        bannerErrors = bannerErrors - AppErrorSource.CALENDAR - AppErrorSource.TASK_TYPES
    }

    LaunchedEffect(authState.user?.userId, authState.user?.username) {
        val u = authState.user
        if (u != null) {
            sessionViewModel.updateSession(u.userId, u.username)
        }
    }

    val appUiState = AppUiState(
        userId = effectiveUserId,
        sessionEpoch = effectiveSessionEpoch,
        activeScreen = activeScreen,
        isOverlayOpen = activeScreen == AppScreen.TASK_TYPES /*|| activeScreen == AppScreen.SETTINGS*/,
        bannerErrors = bannerErrors
    )

    val onAppEvent: (AppUiEvent) -> Unit = { event ->
        when (event) {
            AppUiEvent.OpenCalendar, AppUiEvent.DismissOverlay -> activeScreen = AppScreen.CALENDAR
            AppUiEvent.OpenTaskTypes -> activeScreen = AppScreen.TASK_TYPES
            AppUiEvent.OpenSettings -> activeScreen = AppScreen.SETTINGS
            AppUiEvent.OpenAuthLogon -> activeScreen = AppScreen.AUTH_LOGON
            AppUiEvent.LogoutToDefaultUser -> {
                sessionViewModel.logoutToDefaultUser()
                bannerErrors = emptyMap()
                activeScreen = AppScreen.CALENDAR
            }
            is AppUiEvent.Authenticated -> {
                bannerErrors = bannerErrors - AppErrorSource.AUTH
                activeScreen = AppScreen.CALENDAR
            }
            is AppUiEvent.ReportError -> {
                bannerErrors = bannerErrors + (event.error.source to event.error)
            }
            is AppUiEvent.ClearErrorBySource -> {
                bannerErrors = bannerErrors - event.source
            }
            is AppUiEvent.ClearErrorById -> {
                bannerErrors = bannerErrors.filterValues { it.id != event.id }
            }
        }
    }

    if (appUiState.activeScreen == AppScreen.AUTH_LOGON) {
        AuthGateScreen(viewModel = authViewModel)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        AppErrorBanner(
            error = appUiState.activeBannerError,
            onDismiss = { err -> onAppEvent(AppUiEvent.ClearErrorBySource(err.source)) }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
            val calendarRepository = remember(db) {
                RoomTaskTypeRepository(taskDao = db.taskDao())
            }

            val currentOnAppEvent by rememberUpdatedState(onAppEvent)

            val calendarFactory = remember(calendarRepository, db) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return CalendarViewModel(
                            taskTypeRepository = calendarRepository,
                            taskDao = db.taskDao(),
                            onAppEvent = { event -> currentOnAppEvent(event) }
                        ) as T
                    }
                }
            }
            val calendarVm: CalendarViewModel = viewModel(
                key = "calendar_${appUiState.userId}_${appUiState.sessionEpoch}",
                factory = calendarFactory
            )

            val calendarUiState by calendarVm.uiState.collectAsStateWithLifecycle()

            val statsRepository = remember(db) {
                RoomStatsRepository(taskDao = db.taskDao())
            }
            val statsFactory = remember(statsRepository) {
                object : ViewModelProvider.Factory {
                    @Suppress("UNCHECKED_CAST")
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return StatsViewModel(statsRepository) as T
                    }
                }
            }
            val statsVm: StatsViewModel = viewModel(
                key = "stats_${appUiState.userId}",
                factory = statsFactory
            )
            val statsUiState by statsVm.uiState.collectAsStateWithLifecycle()

            val currentYearForStats = calendarUiState.selectedDate.year

            LaunchedEffect(appUiState.userId, currentYearForStats) {
                if (appUiState.userId.isNotBlank()) {
                    statsVm.bind(userId = appUiState.userId, year = currentYearForStats)
                }
            }

            CalendarRoute(
                userId = appUiState.userId,
                sessionEpoch = appUiState.sessionEpoch,
                viewModel = calendarVm,
                onAppEvent = onAppEvent,
                statsUiState = statsUiState,
                onStatsFiltersChange = { filters -> statsVm.updateFilters(filters) },
                modifier = Modifier.fillMaxSize()
            ) { state, onEvent, contentModifier ->

                CalendarModeContainer(
                    uiState = state,
                    onEvent = onEvent,
                    onAppEvent = onAppEvent,
                    viewModel = calendarVm,
                    statsUiState = statsUiState,
                    onStatsFiltersChange = { filters -> statsVm.updateFilters(filters) },
                    modifier = contentModifier
                )
            }

            when (appUiState.activeScreen) {
                AppScreen.TASK_TYPES -> {
                    val repository = remember(db, appUiState.userId) {
                        RoomTaskTypeRepository(db.taskDao())
                    }
                    val taskTypesVm: TaskTypesViewModel = viewModel(
                        key = "task_types_${appUiState.userId}",
                        factory = remember(appUiState.userId, repository) {
                            TaskTypesViewModel.Factory(
                                userId = appUiState.userId,
                                repository = repository
                            )
                        }
                    )

                    BackHandler { onAppEvent(AppUiEvent.DismissOverlay) }

                    TaskTypesRoute(
                        viewModel = taskTypesVm,
                        onBack = { onAppEvent(AppUiEvent.DismissOverlay) },
                        modifier = Modifier.fillMaxSize()
                    )
                }


                AppScreen.SETTINGS -> {
                    BackHandler { onAppEvent(AppUiEvent.DismissOverlay) }
                    SettingsScreen(
                        appVersion = com.codingmama.draftworkspace.BuildConfig.VERSION_NAME,
                        onBack = { onAppEvent(AppUiEvent.DismissOverlay) },
                        modifier = Modifier.fillMaxSize()
                    )
                }


                AppScreen.CALENDAR, AppScreen.AUTH_LOGON -> Unit
            }
        }
    }
}
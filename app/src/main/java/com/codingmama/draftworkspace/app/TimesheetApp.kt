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
import com.codingmama.draftworkspace.auth.AuthViewModel
import com.codingmama.draftworkspace.auth.SessionViewModel
import com.codingmama.draftworkspace.calendar.*
import com.codingmama.draftworkspace.db.*
import com.codingmama.draftworkspace.tasks.*
 
@Composable
fun TimesheetApp(
    db: TimesheetDatabase,
    sessionViewModel: SessionViewModel,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    val session by sessionViewModel.session.collectAsStateWithLifecycle()
    var activeScreen by rememberSaveable { mutableStateOf(AppScreen.CALENDAR) }
    var bannerErrors by remember {
        mutableStateOf<Map<AppErrorSource,AppBannerError>>(emptyMap())
    }


    val appUiState = AppUiState(
        userId = session.userId,
        sessionEpoch = session.sessionEpoch.toLong(),
        activeScreen = activeScreen,
        isOverlayOpen = activeScreen == AppScreen.TASK_TYPES || activeScreen == AppScreen.SETTINGS
    )

    val onAppEvent: (AppUiEvent) -> Unit = { event ->
        when (event) {
            AppUiEvent.OpenCalendar, AppUiEvent.DismissOverlay -> activeScreen = AppScreen.CALENDAR
            AppUiEvent.OpenTaskTypes -> activeScreen = AppScreen.TASK_TYPES
            AppUiEvent.OpenSettings -> activeScreen = AppScreen.SETTINGS
            AppUiEvent.OpenAuthLogon -> activeScreen = AppScreen.AUTH_LOGON
            AppUiEvent.LogoutToDefaultUser -> {
                sessionViewModel.logoutToDefaultUser()
                activeScreen = AppScreen.CALENDAR
            }
            is AppUiEvent.Authenticated -> {
                // Bump sessionEpoch in SessionViewModel as needed, then return to calendar
                activeScreen = AppScreen.CALENDAR
            }
        }
    }

    if (appUiState.activeScreen == AppScreen.AUTH_LOGON) {
        BackHandler { onAppEvent(AppUiEvent.OpenCalendar) }
        // AuthRoute(authViewModel = authViewModel, onEvent = onAppEvent)
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        val calendarRepository = remember(db) {
            RoomTaskTypeRepository(taskDao = db.taskDao())
        }
        val calendarFactory = remember(calendarRepository, db) {
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CalendarViewModel(
                        taskTypeRepository = calendarRepository,
                        taskDao = db.taskDao()
                    ) as T
                }
            }
        }
        val calendarVm: CalendarViewModel = viewModel(
            key = "calendar_${appUiState.userId}_${appUiState.sessionEpoch}",
            factory = calendarFactory
        )

        CalendarRoute(
            userId = appUiState.userId,
            sessionEpoch = appUiState.sessionEpoch,
            viewModel = calendarVm,
            onAppEvent = onAppEvent,
            modifier = Modifier.fillMaxSize()
        ) { state, onEvent, contentModifier ->
            CalendarModeContainer(
                uiState = state,
                onEvent = onEvent,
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
                // SettingsOverlay(onDismiss = { onAppEvent(AppUiEvent.DismissOverlay) })
            }

            AppScreen.CALENDAR, AppScreen.AUTH_LOGON -> Unit
        }
    }
}

private operator fun MutableState<T>.compareTo(emptyMap: Any): Int {}

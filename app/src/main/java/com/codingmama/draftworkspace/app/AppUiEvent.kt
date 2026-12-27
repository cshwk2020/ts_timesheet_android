package com.codingmama.draftworkspace.app

import com.codingmama.draftworkspace.app.error.AppBannerError
import com.codingmama.draftworkspace.app.error.AppErrorSource

/*
CalendarViewModel / TaskTypesViewModel / AuthViewModel
  └─► onAppEvent(AppUiEvent.ReportError(AppBannerError(source = ..., ...)))
        └─► TimesheetApp updates appUiState.bannerErrors[source]
              └─► CalendarShellScreen renders appUiState.activeBannerError
                    └─► Dismiss button sends ClearErrorBySource(error.source)
*/

sealed interface AppUiEvent {
    data object OpenCalendar : AppUiEvent
    data object DismissOverlay : AppUiEvent
    data object OpenTaskTypes : AppUiEvent
    data object OpenSettings : AppUiEvent
    data object OpenAuthLogon : AppUiEvent
    data object LogoutToDefaultUser : AppUiEvent
    data class Authenticated(val userId: String) : AppUiEvent

    data class ReportError(val error: AppBannerError) : AppUiEvent
    data class ClearErrorBySource(val source: AppErrorSource) : AppUiEvent
    data class ClearErrorById(val id: String) : AppUiEvent
}
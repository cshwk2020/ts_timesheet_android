package com.codingmama.draftworkspace.app

import com.codingmama.draftworkspace.app.error.AppBannerError
import com.codingmama.draftworkspace.app.error.AppErrorSource

data class AppUiState(
    val userId: String = "",
    val sessionEpoch: Long = 0L,
    val activeScreen: AppScreen = AppScreen.CALENDAR,
    val isOverlayOpen: Boolean = false,
    val bannerErrors: Map<AppErrorSource, AppBannerError> = emptyMap()
) {
    val activeBannerError: AppBannerError?
        get() = bannerErrors[AppErrorSource.AUTH]
            ?: bannerErrors[AppErrorSource.SYNC]
            ?: bannerErrors[AppErrorSource.APP]
            ?: bannerErrors[AppErrorSource.TASK_TYPES]
            ?: bannerErrors[AppErrorSource.CALENDAR]
}


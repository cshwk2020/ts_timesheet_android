package com.codingmama.draftworkspace.app.error


data class AppBannerError(
    val id: String,
    val source: AppErrorSource,
    val message: String,
    val isDismissible: Boolean = true
)
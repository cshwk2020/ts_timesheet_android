package com.codingmama.draftworkspace

import android.app.Application
import com.codingmama.draftworkspace.db.TimesheetDatabase
import com.codingmama.draftworkspace.db.buildTimesheetDatabase
import com.codingmama.draftworkspace.auth.SessionDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TimesheetApplication : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: TimesheetDatabase by lazy {
        buildTimesheetDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            database.calendarDao().insertUserIfAbsent(
                userId = SessionDefaults.DEFAULT_USER_ID,
                username = SessionDefaults.DEFAULT_DISPLAY_NAME
            )
        }
    }
}
package com.codingmama.draftworkspace.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.codingmama.draftworkspace.auth.AuthUserEntity
import com.codingmama.draftworkspace.auth.UserDao
import com.codingmama.draftworkspace.calendar.CalendarDao
import com.codingmama.draftworkspace.tasks.TaskConverters
import com.codingmama.draftworkspace.tasks.TaskDao
import com.codingmama.draftworkspace.tasks.TaskEntity
import com.codingmama.draftworkspace.tasks.TaskTypeEntity

@Database(
    entities = [AuthUserEntity::class, TaskTypeEntity::class, TaskEntity::class],
    version = 2,
    exportSchema = true
)
@TypeConverters(TaskConverters::class)
abstract class TimesheetDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun calendarDao(): CalendarDao
    abstract fun taskDao(): TaskDao

    companion object {
        const val DEFAULT_USER_ID = "00000000-0000-0000-0000-000000000001"
        const val DEFAULT_USERNAME = "demo"
        const val DEFAULT_SALT = "local_salt_v1"
        const val DEFAULT_PASSWORD = "demo" // replace/hide before any real sharing

        @Volatile
        private var INSTANCE: TimesheetDatabase? = null

        fun getInstance(context: Context): TimesheetDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildTimesheetDatabase(context).also { INSTANCE = it }
            }
        }
    }
}


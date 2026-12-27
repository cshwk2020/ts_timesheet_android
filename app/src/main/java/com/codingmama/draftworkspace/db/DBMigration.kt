package com.codingmama.draftworkspace.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.codingmama.draftworkspace.db.DbRules.TaskOverlapSql

/*
Two Things to Watch Out For
(1) Stale trigger SQL on future edits: Checking sqlite_master skips creation
    if the name is already there—great for zero-hassle upgrades,
    but if you later change the WHEN or EXISTS SQL inside the trigger,
    an old version will stay in place until you drop/recreate it
    (or bump a trigger-version check).
(2) Real schema changes still need migrations: installIfMissing
    solves trigger drift across v1 → v2 → v3 → v99,
    not column/table changes in @Entity classes.
 */


fun buildTimesheetDatabase(context: Context): TimesheetDatabase {
    val appContext = context.applicationContext
    return Room.databaseBuilder(
            context = appContext,
            klass = TimesheetDatabase::class.java,
            name = "timesheet.db"
        ).apply {
            addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    TaskOverlapSql.installIfMissing(db)
                }

                override fun onOpen(db: SupportSQLiteDatabase) {
                    super.onOpen(db)
                    TaskOverlapSql.installIfMissing(db)
                }
            })
            fallbackToDestructiveMigration(dropAllTablesDestructively = true) // or dropAllTables = true if your build accepts it
        }.build()
    }

private fun RoomDatabase.Builder<TimesheetDatabase>.fallbackToDestructiveMigration(
    dropAllTablesDestructively: Boolean
) {
}

/*
fun buildTimesheetDatabase(context: Context): TimesheetDatabase {
    val appContext = context.applicationContext
    return Room.databaseBuilder(
        context = appContext,
        klass = TimesheetDatabase::class.java,
        name = "timesheet.db"
    )
    .fallbackToDestructiveMigration(dropAllTables = true)
    .addCallback(object : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            TaskOverlapSql.installIfMissing(db)
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            TaskOverlapSql.installIfMissing(db)
        }
    })
    .build()
}
*/
 
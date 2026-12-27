package com.codingmama.draftworkspace.db.DbRules

import androidx.sqlite.db.SupportSQLiteDatabase

object TaskOverlapSql {
    private const val INSERT_TRIGGER_NAME = "trg_tasks_prevent_overlap_insert"
    private const val UPDATE_TRIGGER_NAME = "trg_tasks_prevent_overlap_update"

    private const val CREATE_INSERT_TRIGGER = """
        CREATE TRIGGER IF NOT EXISTS $INSERT_TRIGGER_NAME
        BEFORE INSERT ON tasks
        WHEN NEW.deleted_at IS NULL
        BEGIN
            SELECT RAISE(ABORT, 'TASK_OVERLAP')
            WHERE EXISTS (
                SELECT 1
                FROM tasks existing
                WHERE existing.user_id = NEW.user_id
                  AND existing.deleted_at IS NULL
                  AND existing.id != NEW.id
                  AND existing.from_timestamp < NEW.to_timestamp
                  AND existing.to_timestamp > NEW.from_timestamp
            );
        END
    """

    private const val CREATE_UPDATE_TRIGGER = """
        CREATE TRIGGER IF NOT EXISTS $UPDATE_TRIGGER_NAME
        BEFORE UPDATE OF from_timestamp, to_timestamp, user_id, deleted_at ON tasks
        WHEN NEW.deleted_at IS NULL
        BEGIN
            SELECT RAISE(ABORT, 'TASK_OVERLAP')
            WHERE EXISTS (
                SELECT 1
                FROM tasks existing
                WHERE existing.user_id = NEW.user_id
                  AND existing.deleted_at IS NULL
                  AND existing.id != NEW.id
                  AND existing.from_timestamp < NEW.to_timestamp
                  AND existing.to_timestamp > NEW.from_timestamp
            );
        END
    """

    private fun triggerExists(db: SupportSQLiteDatabase, name: String): Boolean {
        db.query(
            "SELECT 1 FROM sqlite_master WHERE type = 'trigger' AND name = ? LIMIT 1",
            arrayOf(name)
        ).use { cursor ->
            return cursor.moveToFirst()
        }
    }

    fun installIfMissing(db: SupportSQLiteDatabase) {
        if (!triggerExists(db, INSERT_TRIGGER_NAME)) {
            db.execSQL(CREATE_INSERT_TRIGGER)
        }
        if (!triggerExists(db, UPDATE_TRIGGER_NAME)) {
            db.execSQL(CREATE_UPDATE_TRIGGER)
        }
    }
}
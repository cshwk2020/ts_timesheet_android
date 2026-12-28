package com.codingmama.draftworkspace.tasks

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {


    // ---- Year mode Stat
    @Query(
        """
    SELECT * FROM tasks
    WHERE user_id = :userId
      AND deleted_at IS NULL
      AND from_timestamp >= :rangeStart
      AND from_timestamp <= :rangeEnd
    ORDER BY from_timestamp ASC
    """
    )
    fun observeTasksForYearRange(
        userId: String,
        rangeStart: Long,
        rangeEnd: Long
    ): Flow<List<TaskEntity>>



    // ---- Task types ----

    @Query("SELECT * FROM task_types WHERE id = :id LIMIT 1")
    suspend fun getTaskTypeById(id: String): TaskTypeEntity?


    @Query(
        """
        SELECT * FROM task_types
        WHERE user_id = :userId
          AND (:includeDeleted = 1 OR deleted_at IS NULL)
        ORDER BY name ASC
        """
    )
    fun observeTaskTypes(
        userId: String,
        includeDeleted: Boolean
    ): Flow<List<TaskTypeEntity>>

    @Query("UPDATE task_types SET deleted_at = :deletedAt WHERE id = :id")
    suspend fun setTaskTypeDeletedAt(id: String, deletedAt: Long?)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTaskType(type: TaskTypeEntity)

    // ---- Tasks: writes & soft delete ----

    @Upsert
    suspend fun upsertTask(task: TaskEntity)

    @Query("UPDATE tasks SET deleted_at = :deletedAt WHERE id = :taskId AND user_id = :userId")
    suspend fun softDeleteTask(userId: String, taskId: String, deletedAt: Long)

    // ---- Tasks: date range filters ----

    /**
     * Tasks overlapping [rangeStart, rangeEnd]:
     * task starts on/before range ends AND task ends on/after range starts.
     */
    @Query(
        """
        SELECT * FROM tasks
        WHERE user_id = :userId
          AND deleted_at IS NULL
          AND from_timestamp <= :rangeEnd
          AND to_timestamp   >= :rangeStart
        ORDER BY from_timestamp ASC
        """
    )
    fun observeTasksInRange(
        userId: String,
        rangeStart: Long,
        rangeEnd: Long
    ): Flow<List<TaskEntity>>

    /** Tasks fully contained inside [rangeStart, rangeEnd]. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE user_id = :userId
          AND deleted_at IS NULL
          AND from_timestamp >= :rangeStart
          AND to_timestamp   <= :rangeEnd
        ORDER BY from_timestamp ASC
        """
    )
    fun observeTasksContainedIn(
        userId: String,
        rangeStart: Long,
        rangeEnd: Long
    ): Flow<List<TaskEntity>>

    /** Tasks that start within [rangeStart, rangeEnd]. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE user_id = :userId
          AND deleted_at IS NULL
          AND from_timestamp BETWEEN :rangeStart AND :rangeEnd
        ORDER BY from_timestamp ASC
        """
    )
    fun observeTasksStartingIn(
        userId: String,
        rangeStart: Long,
        rangeEnd: Long
    ): Flow<List<TaskEntity>>

    /** Filter by status + overlapping date range. */
    @Query(
        """
        SELECT * FROM tasks
        WHERE user_id = :userId
          AND deleted_at IS NULL
          AND status = :status
          AND from_timestamp <= :rangeEnd
          AND to_timestamp   >= :rangeStart
        ORDER BY from_timestamp ASC
        """
    )
    fun observeTasksInRangeByStatus(
        userId: String,
        rangeStart: Long,
        rangeEnd: Long,
        status: TaskStatus
    ): Flow<List<TaskEntity>>
}
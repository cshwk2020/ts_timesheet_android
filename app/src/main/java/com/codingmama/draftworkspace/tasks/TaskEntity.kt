package com.codingmama.draftworkspace.tasks

import androidx.room.*
import com.codingmama.draftworkspace.auth.AuthUserEntity
import com.codingmama.draftworkspace.sync.SyncStatus
import com.codingmama.draftworkspace.tasks.TaskItem;

class TaskConverters {
    @TypeConverter
    fun fromStatus(status: TaskStatus): String = status.dbValue

    @TypeConverter
    fun toStatus(value: String): TaskStatus = TaskStatus.fromDbValue(value)
}

@Entity(
    tableName = "tasks",
    indices = [
        Index("user_id"),
        Index("task_type_id"),
        Index(value = ["user_id", "from_timestamp"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = AuthUserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = TaskTypeEntity::class,
            parentColumns = ["id"],
            childColumns = ["task_type_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TaskEntity(
    @PrimaryKey val id: String, // UUID string
    @ColumnInfo(name = "user_id") val userId: String,
    @ColumnInfo(name = "task_type_id") val taskTypeId: String,
    @ColumnInfo(name = "from_datetime") val fromDateTime: String,
    @ColumnInfo(name = "to_datetime") val toDateTime: String,
    @ColumnInfo(name = "from_timestamp") val fromTimestamp: Long,
    @ColumnInfo(name = "to_timestamp") val toTimestamp: Long,
    @ColumnInfo(name = "task_details") val taskDetails: String,
    @ColumnInfo(name = "difficulty_level") val difficultyLevel: Double? = null,
    val status:TaskStatus = TaskStatus.PLANNED,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
)

fun TaskEntity.toTaskItem(): TaskItem = TaskItem(
    id = id,
    taskDetails = taskDetails,
    taskTypeId = taskTypeId,
    fromTimestampMs = fromTimestamp,
    toTimestampMs = toTimestamp,
    status = status,
    difficultyLevel = difficultyLevel?: 0.0,
    syncStatus = SyncStatus.IDLE
)



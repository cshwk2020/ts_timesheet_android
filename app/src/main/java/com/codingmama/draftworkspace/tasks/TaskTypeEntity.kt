package com.codingmama.draftworkspace.tasks

import com.codingmama.draftworkspace.auth.*;
import com.codingmama.draftworkspace.auth.AuthUserEntity;

import androidx.room.*
@Entity(
    tableName = "task_types",
    indices = [Index("user_id")],
    foreignKeys = [
        ForeignKey(
            entity = AuthUserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class TaskTypeEntity(
    @PrimaryKey val id: String, // UUID string
    @ColumnInfo(name = "user_id") val userId: String,
    val name: String,
    val color: String? = null,
    @ColumnInfo(name = "deleted_at") val deletedAt: Long? = null
)


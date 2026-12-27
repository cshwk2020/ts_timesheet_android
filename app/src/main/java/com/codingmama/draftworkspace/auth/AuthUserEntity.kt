package com.codingmama.draftworkspace.auth

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "auth_user_table")
data class AuthUserEntity(
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,
    val username: String,
    @ColumnInfo(name = "password_hash")
    val passwordHash: String? = null,
    @ColumnInfo(name = "password_salt")
    val passwordSalt: String? = null,
    @ColumnInfo(name = "jwt_ttl_hours")
    val jwtTtlHours: Int? = null,
    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null
)
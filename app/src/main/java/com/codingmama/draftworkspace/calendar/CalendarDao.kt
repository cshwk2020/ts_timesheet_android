package com.codingmama.draftworkspace.calendar

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.codingmama.draftworkspace.auth.AuthUserEntity

@Dao
interface CalendarDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserIfAbsent(user: AuthUserEntity)

    suspend fun insertUserIfAbsent(userId: String, username: String) {
        insertUserIfAbsent(
            AuthUserEntity(
                userId = userId,
                username = username,
                passwordHash = null,
                passwordSalt = null,
                jwtTtlHours = null,
                deletedAt = null
            )
        )
    }
}
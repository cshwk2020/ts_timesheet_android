package com.codingmama.draftworkspace.auth

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: AuthUserEntity)

    @Query("SELECT * FROM auth_user_table WHERE username = :username AND deleted_at IS NULL LIMIT 1")
    suspend fun findByUsername(username: String): AuthUserEntity?

    @Query("SELECT * FROM auth_user_table WHERE user_id = :userId AND deleted_at IS NULL LIMIT 1")
    suspend fun findById(userId: String): AuthUserEntity?

    @Query("SELECT * FROM auth_user_table WHERE deleted_at IS NULL LIMIT 1")
    fun observeFirstUser(): Flow<AuthUserEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: AuthUserEntity)
}
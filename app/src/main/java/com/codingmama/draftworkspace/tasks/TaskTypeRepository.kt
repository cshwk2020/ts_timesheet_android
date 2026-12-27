package com.codingmama.draftworkspace.tasks

import kotlinx.coroutines.flow.Flow

interface TaskTypeRepository {
    fun observeActiveTypes(userId: String): Flow<List<TaskTypeUiModel>>
    fun observeAllTypes(userId: String): Flow<List<TaskTypeUiModel>>
    suspend fun upsertType(userId: String, id: String?, name: String, colorHex: Long)
    suspend fun setArchived(id: String, archived: Boolean)
}
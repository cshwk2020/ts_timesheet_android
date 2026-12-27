package com.codingmama.draftworkspace.tasks

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.util.UUID

class RoomTaskTypeRepository(
    private val taskDao: TaskDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : TaskTypeRepository {

    override fun observeActiveTypes(userId: String): Flow<List<TaskTypeUiModel>> =
        taskDao.observeTaskTypes(userId = userId, includeDeleted = false)
            .map { list -> list.map { it.toUiModel() } }
            .flowOn(ioDispatcher)

    override fun observeAllTypes(userId: String): Flow<List<TaskTypeUiModel>> =
        taskDao.observeTaskTypes(userId = userId, includeDeleted = true)
            .map { list -> list.map { it.toUiModel() } }
            .flowOn(ioDispatcher)

    fun observeTaskTypes(userId: String, includeDeleted: Boolean = true): Flow<List<TaskTypeUiModel>> =
        taskDao.observeTaskTypes(userId = userId, includeDeleted = includeDeleted)
            .map { list -> list.map { it.toUiModel() } }
            .flowOn(ioDispatcher)

    override suspend fun upsertType(
        userId: String,
        id: String?,
        name: String,
        colorHex: Long
    ) = withContext(ioDispatcher) {
        val entity = TaskTypeEntity(
            id = id ?: UUID.randomUUID().toString(),
            userId = userId,
            name = name.trim(),
            color = colorHex.toHexColor(),
            deletedAt = null
        )
        taskDao.upsertTaskType(entity)
    }

    override suspend fun setArchived(id: String, archived: Boolean) =
        withContext(ioDispatcher) {
            val timestamp = if (archived) System.currentTimeMillis() else null
            taskDao.setTaskTypeDeletedAt(id = id, deletedAt = timestamp)
        }
}




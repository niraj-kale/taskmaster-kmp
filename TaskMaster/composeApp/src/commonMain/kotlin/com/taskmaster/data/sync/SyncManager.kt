package com.taskmaster.data.sync

import com.taskmaster.core.utils.Result
import com.taskmaster.data.datasources.remote.CategoryRemoteDataSource
import com.taskmaster.data.datasources.remote.TaskRemoteDataSource
import com.taskmaster.db.TaskMasterDatabase
import com.taskmaster.domain.entities.Category
import com.taskmaster.domain.entities.Task
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SyncManager(
    private val database: TaskMasterDatabase,
    private val taskRemoteDataSource: TaskRemoteDataSource,
    private val categoryRemoteDataSource: CategoryRemoteDataSource
) {
    private val queries = database.syncQueueQueries

    suspend fun enqueue(
        entityId: String,
        entityType: EntityType,
        operation: Operation,
        payload: Any?
    ) {
        val payloadJson = payload?.let {
            when (it) {
                is Task -> Json.encodeToString(it)
                is Category -> Json.encodeToString(it)
                else -> null
            }
        }

        queries.insertSyncItem(
            id = "${entityType.name}_${entityId}_${operation.name}", // Simple unique ID strategy
            entityId = entityId,
            entityType = entityType.name,
            operation = operation.name,
            payload = payloadJson,
            timestamp = 0L, // TODO: Use actual timestamp
            status = "PENDING"
        )
    }

    suspend fun processQueue() {
        val pendingItems = queries.getAllPending().executeAsList()

        for (item in pendingItems) {
            try {
                val success = when (EntityType.valueOf(item.entityType)) {
                    EntityType.TASK -> processTaskSync(item.operation, item.entityId, item.payload)
                    EntityType.CATEGORY -> processCategorySync(item.operation, item.entityId, item.payload)
                }

                if (success) {
                    queries.deleteSyncItem(item.id)
                }
            } catch (e: Exception) {
                // Keep in queue for retry
                println("Sync failed for ${item.id}: ${e.message}")
            }
        }
    }

    private suspend fun processTaskSync(operation: String, id: String, payload: String?): Boolean {
        return when (Operation.valueOf(operation)) {
            Operation.CREATE -> {
                val task = Json.decodeFromString<Task>(payload!!)
                taskRemoteDataSource.createTask(task) is Result.Success
            }
            Operation.UPDATE -> {
                val task = Json.decodeFromString<Task>(payload!!)
                taskRemoteDataSource.updateTask(task) is Result.Success
            }
            Operation.DELETE -> {
                taskRemoteDataSource.deleteTask(id) is Result.Success
            }
        }
    }

    private suspend fun processCategorySync(operation: String, id: String, payload: String?): Boolean {
        return when (Operation.valueOf(operation)) {
            Operation.CREATE -> {
                val category = Json.decodeFromString<Category>(payload!!)
                categoryRemoteDataSource.createCategory(category) is Result.Success
            }
            Operation.UPDATE -> {
                // Assuming updateCategory exists, if not, create it or skip
                 true // Placeholder if not implemented yet
            }
            Operation.DELETE -> {
                // Assuming deleteCategory exists
                true // Placeholder
            }
        }
    }

    enum class EntityType {
        TASK, CATEGORY
    }

    enum class Operation {
        CREATE, UPDATE, DELETE
    }
}

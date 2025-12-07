package com.taskmaster.data.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.data.datasources.local.TaskLocalDataSource
import com.taskmaster.data.datasources.remote.TaskRemoteDataSource
import com.taskmaster.data.sync.SyncManager
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.TaskRepository

class TaskRepositoryImpl(
    private val taskRemoteDataSource: TaskRemoteDataSource,
    private val taskLocalDataSource: TaskLocalDataSource,
    private val syncManager: SyncManager
) : TaskRepository {

    override suspend fun getTasks(userId: String): Result<List<Task>> {
        // Offline-first: Read from local first for immediate response
        val localTasks = taskLocalDataSource.getTasks(userId)
        
        // Then sync with remote in background
        return try {
            when (val remoteResult = taskRemoteDataSource.getTasks(userId)) {
                is Result.Success -> {
                    // Merge remote data into local cache (INSERT OR REPLACE handles duplicates)
                    remoteResult.data.forEach { task ->
                        taskLocalDataSource.insertTask(task)
                    }
                    // Return merged data from local (which now includes remote updates)
                    val updatedTasks = taskLocalDataSource.getTasks(userId)
                    Result.Success(updatedTasks)
                }
                is Result.Error -> {
                    // Remote failed - return local data
                    Result.Success(localTasks)
                }
            }
        } catch (e: Exception) {
            // Offline mode - return local data
            Result.Success(localTasks)
        }
    }

    override suspend fun createTask(task: Task): Result<Task> {
        // Write to local first
        taskLocalDataSource.insertTask(task)
        
        // Queue for sync
        syncManager.enqueue(
            entityId = task.id,
            entityType = SyncManager.EntityType.TASK,
            operation = SyncManager.Operation.CREATE,
            payload = task
        )

        // Try immediate sync (best effort)
        try {
            syncManager.processQueue()
        } catch (e: Exception) {
            // Ignore, background worker will handle it
        }

        return Result.Success(task)
    }

    override suspend fun updateTask(task: Task): Result<Task> {
        // Write to local first
        taskLocalDataSource.updateTask(task)
        
        // Queue for sync
        syncManager.enqueue(
            entityId = task.id,
            entityType = SyncManager.EntityType.TASK,
            operation = SyncManager.Operation.UPDATE,
            payload = task
        )

        // Try immediate sync (best effort)
        try {
            syncManager.processQueue()
        } catch (e: Exception) {
            // Ignore, background worker will handle it
        }

        return Result.Success(task)
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        // Delete from local first
        taskLocalDataSource.deleteTask(taskId)
        
        // Queue for sync
        syncManager.enqueue(
            entityId = taskId,
            entityType = SyncManager.EntityType.TASK,
            operation = SyncManager.Operation.DELETE,
            payload = null
        )

        // Try immediate sync (best effort)
        try {
            syncManager.processQueue()
        } catch (e: Exception) {
            // Ignore, background worker will handle it
        }

        return Result.Success(Unit)
    }
}

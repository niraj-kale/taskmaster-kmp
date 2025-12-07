package com.taskmaster.data.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.data.datasources.local.CategoryLocalDataSource
import com.taskmaster.data.datasources.remote.CategoryRemoteDataSource
import com.taskmaster.domain.entities.Category
import com.taskmaster.domain.repositories.CategoryRepository
import com.taskmaster.data.sync.SyncManager
import kotlinx.coroutines.flow.first

class CategoryRepositoryImpl(
    private val categoryRemoteDataSource: CategoryRemoteDataSource,
    private val categoryLocalDataSource: CategoryLocalDataSource,
    private val syncManager: SyncManager
) : CategoryRepository {

    override suspend fun getCategories(userId: String): Result<List<Category>> {
        return try {
            // Fetch from remote and update local
            val remoteResult = categoryRemoteDataSource.getCategories(userId)
            if (remoteResult is Result.Success) {
                remoteResult.data.forEach { category ->
                    categoryLocalDataSource.insertCategory(category)
                }
            }
            
            // Return local data
            val localCategories = categoryLocalDataSource.getCategories(userId).first()
            if (localCategories.isNotEmpty()) {
                Result.Success(localCategories)
            } else {
                remoteResult
            }
        } catch (e: Exception) {
            // Fallback to local on error
            try {
                val localCategories = categoryLocalDataSource.getCategories(userId).first()
                Result.Success(localCategories)
            } catch (localException: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun createCategory(category: Category): Result<Category> {
        // Save to local first (optimistic)
        categoryLocalDataSource.insertCategory(category)
        
        // Queue for sync
        syncManager.enqueue(
            entityId = category.id,
            entityType = SyncManager.EntityType.CATEGORY,
            operation = SyncManager.Operation.CREATE,
            payload = category
        )

        // Try immediate sync (best effort)
        try {
            syncManager.processQueue()
        } catch (e: Exception) {
            // Ignore, background worker will handle it
        }

        return Result.Success(category)
    }
}

package com.taskmaster.data.datasources.local

import com.taskmaster.domain.entities.Category
import kotlinx.coroutines.flow.Flow

interface CategoryLocalDataSource {
    fun getCategories(userId: String): Flow<List<Category>>
    suspend fun insertCategory(category: Category)
    suspend fun deleteAll()
}

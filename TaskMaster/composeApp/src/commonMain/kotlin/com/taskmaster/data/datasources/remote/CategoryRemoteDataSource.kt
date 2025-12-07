package com.taskmaster.data.datasources.remote

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Category

interface CategoryRemoteDataSource {
    suspend fun getCategories(userId: String): Result<List<Category>>
    suspend fun createCategory(category: Category): Result<Category>
}

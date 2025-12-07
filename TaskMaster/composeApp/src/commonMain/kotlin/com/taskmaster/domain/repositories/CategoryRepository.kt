package com.taskmaster.domain.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Category

interface CategoryRepository {
    suspend fun getCategories(userId: String): Result<List<Category>>
    suspend fun createCategory(category: Category): Result<Category>
}

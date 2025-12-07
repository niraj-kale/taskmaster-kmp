package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Category
import com.taskmaster.domain.repositories.CategoryRepository

class GetCategoriesUseCase(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(userId: String): Result<List<Category>> {
        return categoryRepository.getCategories(userId)
    }
}

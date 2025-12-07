package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Category
import com.taskmaster.domain.repositories.CategoryRepository

class CreateCategoryUseCase(
    private val categoryRepository: CategoryRepository
) {
    suspend operator fun invoke(category: Category): Result<Category> {
        return categoryRepository.createCategory(category)
    }
}

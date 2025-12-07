package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.TaskRepository

class GetTasksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(
        userId: String,
        filterByCategory: String? = null
    ): Result<List<Task>> {
        return when (val result = taskRepository.getTasks(userId)) {
            is Result.Success -> {
                val filteredTasks = if (filterByCategory != null) {
                    result.data.filter { it.categoryId == filterByCategory }
                } else {
                    result.data
                }
                Result.Success(filteredTasks)
            }
            is Result.Error -> result
        }
    }
}

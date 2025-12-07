package com.taskmaster.domain.usecases

import com.taskmaster.domain.entities.Task

class FilterTasksUseCase {
    operator fun invoke(
        tasks: List<Task>,
        categoryId: String? = null,
        completionStatus: Boolean? = null
    ): List<Task> {
        var filteredTasks = tasks

        // Filter by category if specified
        if (categoryId != null) {
            filteredTasks = filteredTasks.filter { it.categoryId == categoryId }
        }

        // Filter by completion status if specified
        if (completionStatus != null) {
            filteredTasks = filteredTasks.filter { it.isCompleted == completionStatus }
        }

        return filteredTasks
    }
}

package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.TaskRepository

class GetTasksUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(userId: String): Result<List<Task>> {
        return taskRepository.getTasks(userId)
    }
}

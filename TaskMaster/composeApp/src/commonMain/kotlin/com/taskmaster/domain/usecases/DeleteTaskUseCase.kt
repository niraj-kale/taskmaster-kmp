package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.repositories.TaskRepository

class DeleteTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String): Result<Unit> {
        return taskRepository.deleteTask(taskId)
    }
}

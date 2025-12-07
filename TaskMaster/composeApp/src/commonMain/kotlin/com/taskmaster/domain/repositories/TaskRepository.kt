package com.taskmaster.domain.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Task

interface TaskRepository {
    suspend fun getTasks(userId: String): Result<List<Task>>
    suspend fun createTask(task: Task): Result<Task>
    suspend fun updateTask(task: Task): Result<Task>
    suspend fun deleteTask(taskId: String): Result<Unit>
}

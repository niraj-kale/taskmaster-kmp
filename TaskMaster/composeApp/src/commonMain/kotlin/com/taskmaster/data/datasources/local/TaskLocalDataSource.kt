package com.taskmaster.data.datasources.local

import com.taskmaster.domain.entities.Task

interface TaskLocalDataSource {
    suspend fun getTasks(userId: String): List<Task>
    suspend fun insertTask(task: Task)
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: String)
    suspend fun clearAll()
}

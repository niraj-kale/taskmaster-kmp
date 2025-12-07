package com.taskmaster.data.datasources.local

import com.taskmaster.db.TaskMasterDatabase
import com.taskmaster.domain.entities.Task

class TaskLocalDataSourceImpl(
    database: TaskMasterDatabase
) : TaskLocalDataSource {
    private val queries = database.taskQueries

    override suspend fun getTasks(userId: String): List<Task> {
        return queries.getTasks(userId).executeAsList().map { entity ->
            Task(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                isCompleted = entity.isCompleted == 1L,
                createdAt = entity.createdAt,
                userId = entity.userId
            )
        }
    }

    override suspend fun insertTask(task: Task) {
        queries.insertTask(
            id = task.id,
            title = task.title,
            description = task.description,
            isCompleted = if (task.isCompleted) 1L else 0L,
            createdAt = task.createdAt,
            userId = task.userId
        )
    }

    override suspend fun updateTask(task: Task) {
        queries.updateTask(
            title = task.title,
            description = task.description,
            isCompleted = if (task.isCompleted) 1L else 0L,
            createdAt = task.createdAt,
            userId = task.userId,
            id = task.id
        )
    }

    override suspend fun deleteTask(taskId: String) {
        queries.deleteTask(taskId)
    }

    override suspend fun clearAll() {
        queries.clearAll()
    }
}

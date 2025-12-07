package com.taskmaster.data.datasources.remote

import com.taskmaster.core.utils.Result
import com.taskmaster.data.mappers.toDomain
import com.taskmaster.data.mappers.toDto
import com.taskmaster.data.models.TaskDto
import com.taskmaster.domain.entities.Task
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

class FirebaseTaskDataSource : TaskRemoteDataSource {
    private val firestore by lazy { Firebase.firestore }
    private val tasksCollection by lazy { firestore.collection("tasks") }

    override suspend fun getTasks(userId: String): Result<List<Task>> {
        return try {
            val querySnapshot = tasksCollection.get()
            val tasks = querySnapshot.documents
                .mapNotNull { document ->
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val data = document.data() as? Map<String, Any?> ?: return@mapNotNull null
                        TaskDto(
                            id = document.id,
                            title = (data["title"] as? String) ?: "",
                            description = (data["description"] as? String) ?: "",
                            isCompleted = (data["isCompleted"] as? Boolean) ?: false,
                            createdAt = ((data["createdAt"] as? Number)?.toLong()) ?: 0L,
                            userId = (data["userId"] as? String) ?: ""
                        ).toDomain()
                    } catch (e: Exception) {
                        null
                    }
                }
                .filter { it.userId == userId }
            Result.Success(tasks)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun createTask(task: Task): Result<Task> {
        return try {
            val taskDto = task.toDto()
            val data = mapOf(
                "id" to taskDto.id,
                "title" to taskDto.title,
                "description" to taskDto.description,
                "isCompleted" to taskDto.isCompleted,
                "createdAt" to taskDto.createdAt,
                "userId" to taskDto.userId
            )
            tasksCollection.document(task.id).set(data)
            Result.Success(task)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun updateTask(task: Task): Result<Task> {
        return try {
            val taskDto = task.toDto()
            val data = mapOf(
                "id" to taskDto.id,
                "title" to taskDto.title,
                "description" to taskDto.description,
                "isCompleted" to taskDto.isCompleted,
                "createdAt" to taskDto.createdAt,
                "userId" to taskDto.userId
            )
            tasksCollection.document(task.id).set(data)
            Result.Success(task)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        return try {
            tasksCollection.document(taskId).delete()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

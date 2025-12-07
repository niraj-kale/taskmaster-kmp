package com.taskmaster.data.datasources.remote

import com.taskmaster.core.utils.Result
import com.taskmaster.data.mappers.toDomain
import com.taskmaster.data.mappers.toDto
import com.taskmaster.data.models.CategoryDto
import com.taskmaster.domain.entities.Category
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

class FirebaseCategoryDataSource : CategoryRemoteDataSource {
    private val firestore by lazy { Firebase.firestore }
    private val categoriesCollection by lazy { firestore.collection("categories") }

    override suspend fun getCategories(userId: String): Result<List<Category>> {
        return try {
            val querySnapshot = categoriesCollection.get()
            val categories = querySnapshot.documents
                .mapNotNull { document ->
                    try {
                        @Suppress("UNCHECKED_CAST")
                        val data = document.data() as? Map<String, Any?> ?: return@mapNotNull null
                        CategoryDto(
                            id = document.id,
                            name = (data["name"] as? String) ?: "",
                            color = (data["color"] as? String) ?: "",
                            userId = (data["userId"] as? String) ?: ""
                        ).toDomain()
                    } catch (e: Exception) {
                        null
                    }
                }
                .filter { it.userId == userId }
            Result.Success(categories)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun createCategory(category: Category): Result<Category> {
        return try {
            val categoryDto = category.toDto()
            val data = mapOf(
                "id" to categoryDto.id,
                "name" to categoryDto.name,
                "color" to categoryDto.color,
                "userId" to categoryDto.userId
            )
            categoriesCollection.document(category.id).set(data)
            Result.Success(category)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }
}

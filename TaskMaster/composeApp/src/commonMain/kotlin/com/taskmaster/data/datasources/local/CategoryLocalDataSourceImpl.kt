package com.taskmaster.data.datasources.local

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.taskmaster.db.TaskMasterDatabase
import com.taskmaster.domain.entities.Category
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class CategoryLocalDataSourceImpl(
    db: TaskMasterDatabase
) : CategoryLocalDataSource {
    private val queries = db.categoryQueries

    override fun getCategories(userId: String): Flow<List<Category>> {
        return queries.getAllCategories(userId)
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { entities ->
                entities.map { entity ->
                    Category(
                        id = entity.id,
                        name = entity.name,
                        color = entity.color,
                        userId = entity.userId
                    )
                }
            }
    }

    override suspend fun insertCategory(category: Category) {
        withContext(Dispatchers.IO) {
            queries.insertCategory(
                id = category.id,
                name = category.name,
                color = category.color,
                userId = category.userId
            )
        }
    }

    override suspend fun deleteAll() {
        withContext(Dispatchers.IO) {
            queries.deleteAll()
        }
    }
}

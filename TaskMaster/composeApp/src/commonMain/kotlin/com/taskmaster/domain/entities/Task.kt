package com.taskmaster.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: String,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long,
    val userId: String,
    val categoryId: String? = null
)

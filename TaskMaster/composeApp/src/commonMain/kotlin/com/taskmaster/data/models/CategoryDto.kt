package com.taskmaster.data.models

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: String,
    val name: String,
    val color: String,
    val userId: String
)

package com.taskmaster.domain.entities

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: String,
    val name: String,
    val color: String,
    val userId: String
)

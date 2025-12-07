package com.taskmaster.data.mappers

import com.taskmaster.data.models.CategoryDto
import com.taskmaster.domain.entities.Category

fun CategoryDto.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        color = color,
        userId = userId
    )
}

fun Category.toDto(): CategoryDto {
    return CategoryDto(
        id = id,
        name = name,
        color = color,
        userId = userId
    )
}

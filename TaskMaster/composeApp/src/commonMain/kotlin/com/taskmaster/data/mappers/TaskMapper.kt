package com.taskmaster.data.mappers

import com.taskmaster.data.models.TaskDto
import com.taskmaster.domain.entities.Task

fun TaskDto.toDomain(): Task {
    return Task(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        userId = userId
    )
}

fun Task.toDto(): TaskDto {
    return TaskDto(
        id = id,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt,
        userId = userId
    )
}

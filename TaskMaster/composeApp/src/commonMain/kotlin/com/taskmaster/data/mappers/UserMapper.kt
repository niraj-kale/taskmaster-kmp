package com.taskmaster.data.mappers

import com.taskmaster.data.models.UserDto
import com.taskmaster.domain.entities.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name
    )
}

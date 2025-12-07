package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.User
import com.taskmaster.domain.repositories.AuthRepository

class SignInWithGoogleUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<User> {
        return authRepository.signInWithGoogle()
    }
}

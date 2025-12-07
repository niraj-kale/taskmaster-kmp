package com.taskmaster.domain.usecases

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.repositories.AuthRepository

class SignOutUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.signOut()
    }
}

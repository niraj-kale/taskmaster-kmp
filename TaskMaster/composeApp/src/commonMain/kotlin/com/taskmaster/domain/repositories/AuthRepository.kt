package com.taskmaster.domain.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.User

interface AuthRepository {
    suspend fun signInWithEmail(email: String, password: String): Result<User>
    suspend fun signUpWithEmail(email: String, password: String): Result<User>
    suspend fun signInWithGoogle(): Result<User>
    suspend fun signOut(): Result<Unit>
    fun getCurrentUser(): User?
}

package com.taskmaster.data.repositories

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.User
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.data.datasources.remote.AuthRemoteDataSource

class AuthRepositoryImpl(
    private val authRemoteDataSource: AuthRemoteDataSource
) : AuthRepository {
    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            authRemoteDataSource.signInWithEmail(email, password)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        return try {
            authRemoteDataSource.signUpWithEmail(email, password)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signInWithGoogle(): Result<User> {
        return try {
            authRemoteDataSource.signInWithGoogle()
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            authRemoteDataSource.signOut()
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getCurrentUser(): User? {
        return authRemoteDataSource.getCurrentUser()
    }
}

package com.taskmaster.data.datasources.remote

import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.User
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth

class FirebaseAuthDataSource : AuthRemoteDataSource {
    private val auth by lazy { Firebase.auth }

    override suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val trimmedEmail = email.trim()
            val result = auth.signInWithEmailAndPassword(trimmedEmail, password)
            val firebaseUser = result.user ?: throw Exception("User is null")
            Result.Success(
                User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: ""
                )
            )
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        return try {
            val trimmedEmail = email.trim()
            val result = auth.createUserWithEmailAndPassword(trimmedEmail, password)
            val firebaseUser = result.user ?: throw Exception("User is null")
            Result.Success(
                User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: "",
                    name = firebaseUser.displayName ?: ""
                )
            )
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override suspend fun signInWithGoogle(): Result<User> {
        return Result.Error(Exception("Google Sign-In not implemented yet"))
    }

    override suspend fun signOut(): Result<Unit> {
        return try {
            auth.signOut()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    override fun getCurrentUser(): User? {
        return auth.currentUser?.let { firebaseUser ->
            User(
                id = firebaseUser.uid,
                email = firebaseUser.email ?: "",
                name = firebaseUser.displayName ?: ""
            )
        }
    }
}

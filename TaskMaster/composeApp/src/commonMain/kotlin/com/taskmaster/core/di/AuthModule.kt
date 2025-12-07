package com.taskmaster.core.di

import com.taskmaster.data.datasources.remote.AuthRemoteDataSource
import com.taskmaster.data.datasources.remote.FirebaseAuthDataSource
import com.taskmaster.data.repositories.AuthRepositoryImpl
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.domain.usecases.SignInUseCase
import com.taskmaster.domain.usecases.SignInWithGoogleUseCase
import com.taskmaster.domain.usecases.SignOutUseCase
import com.taskmaster.domain.usecases.SignUpUseCase
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val authModule = module {
    singleOf(::FirebaseAuthDataSource) { bind<AuthRemoteDataSource>() }
    singleOf(::AuthRepositoryImpl) { bind<AuthRepository>() }
    singleOf(::SignInUseCase)
    singleOf(::SignUpUseCase)
    singleOf(::SignInWithGoogleUseCase)
    singleOf(::SignOutUseCase)
}

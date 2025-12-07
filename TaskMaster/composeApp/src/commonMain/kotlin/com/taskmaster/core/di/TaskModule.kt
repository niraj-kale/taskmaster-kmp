package com.taskmaster.core.di

import com.taskmaster.data.datasources.local.TaskLocalDataSource
import com.taskmaster.data.datasources.remote.TaskRemoteDataSource
import com.taskmaster.data.datasources.remote.FirebaseTaskDataSource
import com.taskmaster.data.repositories.TaskRepositoryImpl
import com.taskmaster.domain.repositories.TaskRepository
import com.taskmaster.domain.usecases.CreateTaskUseCase
import com.taskmaster.domain.usecases.DeleteTaskUseCase
import com.taskmaster.domain.usecases.GetTasksUseCase
import com.taskmaster.domain.usecases.UpdateTaskUseCase
import com.taskmaster.data.sync.SyncManager
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val taskModule = module {
    singleOf(::FirebaseTaskDataSource) { bind<TaskRemoteDataSource>() }
    single<TaskRepository> { TaskRepositoryImpl(get<TaskRemoteDataSource>(), get<TaskLocalDataSource>(), get<SyncManager>()) }
    singleOf(::GetTasksUseCase)
    singleOf(::CreateTaskUseCase)
    singleOf(::UpdateTaskUseCase)
    singleOf(::DeleteTaskUseCase)
}

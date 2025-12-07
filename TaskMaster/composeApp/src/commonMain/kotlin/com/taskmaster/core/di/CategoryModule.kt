package com.taskmaster.core.di

import com.taskmaster.data.datasources.remote.CategoryRemoteDataSource
import com.taskmaster.data.datasources.remote.FirebaseCategoryDataSource
import com.taskmaster.data.repositories.CategoryRepositoryImpl
import com.taskmaster.domain.repositories.CategoryRepository
import com.taskmaster.domain.usecases.CreateCategoryUseCase
import com.taskmaster.domain.usecases.GetCategoriesUseCase
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val categoryModule = module {
    singleOf(::FirebaseCategoryDataSource) { bind<CategoryRemoteDataSource>() }
    singleOf(::CategoryRepositoryImpl) { bind<CategoryRepository>() }
    // Note: CategoryRepositoryImpl now takes SyncManager, which Koin will resolve automatically since it's singleOf
    singleOf(::GetCategoriesUseCase)
    singleOf(::CreateCategoryUseCase)
}

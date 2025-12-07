package com.taskmaster.core.di

import com.taskmaster.data.datasources.local.CategoryLocalDataSource
import com.taskmaster.data.datasources.local.CategoryLocalDataSourceImpl
import com.taskmaster.data.datasources.local.TaskLocalDataSource
import com.taskmaster.data.datasources.local.TaskLocalDataSourceImpl
import com.taskmaster.db.TaskMasterDatabase
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val databaseModule = module {
    single { TaskMasterDatabase(get()) }
    singleOf(::TaskLocalDataSourceImpl) { bind<TaskLocalDataSource>() }
    singleOf(::CategoryLocalDataSourceImpl) { bind<CategoryLocalDataSource>() }
}

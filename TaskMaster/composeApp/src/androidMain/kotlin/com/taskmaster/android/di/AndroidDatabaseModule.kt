package com.taskmaster.android.di

import com.taskmaster.data.database.DatabaseDriverFactory
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val androidDatabaseModule = module {
    single { DatabaseDriverFactory(androidContext()).createDriver() }
}

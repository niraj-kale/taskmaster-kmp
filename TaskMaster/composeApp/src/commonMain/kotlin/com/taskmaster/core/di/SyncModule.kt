package com.taskmaster.core.di

import com.taskmaster.data.sync.SyncManager
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val syncModule = module {
    singleOf(::SyncManager)
}

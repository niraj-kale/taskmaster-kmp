package com.taskmaster.android.di

import com.taskmaster.android.viewmodels.CreateTaskViewModel
import com.taskmaster.android.viewmodels.TaskListViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val androidTaskModule = module {
    factoryOf(::TaskListViewModel)
    factoryOf(::CreateTaskViewModel)
}

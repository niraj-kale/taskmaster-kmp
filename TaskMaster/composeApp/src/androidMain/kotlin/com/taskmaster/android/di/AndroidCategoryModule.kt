package com.taskmaster.android.di

import com.taskmaster.android.viewmodels.CategoryListViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val androidCategoryModule = module {
    singleOf(::CategoryListViewModel)
}

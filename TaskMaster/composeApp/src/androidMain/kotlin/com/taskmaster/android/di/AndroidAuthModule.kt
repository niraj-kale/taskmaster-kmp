package com.taskmaster.android.di

import com.taskmaster.android.viewmodels.HomeViewModel
import com.taskmaster.android.viewmodels.LoginViewModel
import com.taskmaster.android.viewmodels.SignUpViewModel
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val androidAuthModule = module {
    factoryOf(::LoginViewModel)
    factoryOf(::SignUpViewModel)
    factoryOf(::HomeViewModel)
}

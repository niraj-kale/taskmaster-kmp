package com.taskmaster.android.navigation

sealed class NavRoute(val route: String) {
    object Login : NavRoute("login")
    object SignUp : NavRoute("signup")
    object Home : NavRoute("home")
    object TaskList : NavRoute("taskList")
    object CreateTask : NavRoute("createTask")
}

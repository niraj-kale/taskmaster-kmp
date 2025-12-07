package com.nktest.taskmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.taskmaster.android.di.androidAuthModule
import com.taskmaster.android.di.androidDatabaseModule
import com.taskmaster.android.di.androidTaskModule
import com.taskmaster.android.navigation.NavRoute
import com.taskmaster.android.ui.auth.LoginScreen
import com.taskmaster.android.ui.auth.SignUpScreen
import com.taskmaster.android.ui.home.HomeScreen
import com.taskmaster.android.ui.task.CreateTaskScreen
import com.taskmaster.android.ui.task.TaskListScreen
import com.taskmaster.android.viewmodels.CreateTaskViewModel
import com.taskmaster.android.viewmodels.HomeViewModel
import com.taskmaster.android.viewmodels.LoginViewModel
import com.taskmaster.android.viewmodels.SignUpViewModel
import com.taskmaster.android.viewmodels.TaskListViewModel
import com.taskmaster.core.di.appModule
import com.taskmaster.core.di.authModule
import com.taskmaster.core.di.databaseModule
import com.taskmaster.core.di.taskModule
import com.taskmaster.domain.repositories.AuthRepository
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        startKoin {
            androidContext(this@MainActivity)
            modules(appModule, authModule, androidDatabaseModule, databaseModule, taskModule, androidAuthModule, androidTaskModule)
        }

        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val loginViewModel: LoginViewModel = GlobalContext.get().get()
                val signUpViewModel: SignUpViewModel = GlobalContext.get().get()
                val homeViewModel: HomeViewModel = GlobalContext.get().get()
                val taskListViewModel: TaskListViewModel = GlobalContext.get().get()
                val createTaskViewModel: CreateTaskViewModel = GlobalContext.get().get()
                val authRepository: AuthRepository = GlobalContext.get().get()
                
                val startDestination = remember {
                    if (authRepository.getCurrentUser() != null) {
                        NavRoute.TaskList.route
                    } else {
                        NavRoute.Login.route
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = startDestination
                ) {
                    composable(NavRoute.Login.route) {
                        LoginScreen(
                            viewModel = loginViewModel,
                            onNavigateToSignUp = { navController.navigate(NavRoute.SignUp.route) },
                            onNavigateToHome = { navController.navigate(NavRoute.TaskList.route) { popUpTo(NavRoute.Login.route) { inclusive = true } } }
                        )
                    }
                    composable(NavRoute.SignUp.route) {
                        SignUpScreen(
                            viewModel = signUpViewModel,
                            onNavigateToLogin = { navController.popBackStack() },
                            onNavigateToHome = { navController.navigate(NavRoute.TaskList.route) { popUpTo(NavRoute.Login.route) { inclusive = true } } }
                        )
                    }
                    composable(NavRoute.Home.route) {
                        HomeScreen(
                            viewModel = homeViewModel,
                            onSignOut = {
                                homeViewModel.signOut()
                                navController.navigate(NavRoute.Login.route) { popUpTo(0) { inclusive = true } }
                            },
                            onNavigateToTaskList = {
                                navController.navigate(NavRoute.TaskList.route)
                            }
                        )
                    }
                    composable(NavRoute.TaskList.route) {
                        TaskListScreen(
                            viewModel = taskListViewModel,
                            onNavigateToCreateTask = {
                                navController.navigate(NavRoute.CreateTask.route)
                            },
                            onSignOut = {
                                homeViewModel.signOut()
                                navController.navigate(NavRoute.Login.route) { popUpTo(0) { inclusive = true } }
                            }
                        )
                    }
                    composable(NavRoute.CreateTask.route) {
                        CreateTaskScreen(
                            viewModel = createTaskViewModel,
                            onNavigateToTaskList = {
                                navController.popBackStack()
                                taskListViewModel.loadTasks()
                            }
                        )
                    }
                }
            }
        }
    }
}
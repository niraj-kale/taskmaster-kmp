package com.nktest.taskmaster

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.taskmaster.android.navigation.NavRoute
import com.taskmaster.android.ui.auth.LoginScreen
import com.taskmaster.android.ui.auth.SignUpScreen
import com.taskmaster.android.ui.home.HomeScreen
import com.taskmaster.android.ui.task.CreateTaskScreen
import com.taskmaster.android.ui.task.TaskListScreen
import com.taskmaster.android.viewmodels.CategoryListViewModel
import com.taskmaster.android.viewmodels.CreateTaskViewModel
import com.taskmaster.android.viewmodels.HomeViewModel
import com.taskmaster.android.viewmodels.LoginViewModel
import com.taskmaster.android.viewmodels.SignUpViewModel
import com.taskmaster.android.viewmodels.TaskListViewModel
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.AuthRepository
import org.koin.core.context.GlobalContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)



        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                val loginViewModel: LoginViewModel = GlobalContext.get().get()
                val signUpViewModel: SignUpViewModel = GlobalContext.get().get()
                val homeViewModel: HomeViewModel = GlobalContext.get().get()
                val taskListViewModel: TaskListViewModel = GlobalContext.get().get()
                val categoryListViewModel: CategoryListViewModel = GlobalContext.get().get()
                val createTaskViewModel: CreateTaskViewModel = GlobalContext.get().get()
                val authRepository: AuthRepository = GlobalContext.get().get()
                var taskToEdit by remember { mutableStateOf<Task?>(null) }
                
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
                            categoryViewModel = categoryListViewModel,
                            onNavigateToCreateTask = {
                                taskToEdit = null
                                navController.navigate(NavRoute.CreateTask.route)
                            },
                            onNavigateToEditTask = { task ->
                                taskToEdit = task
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
                            categoryViewModel = categoryListViewModel,
                            task = taskToEdit,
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
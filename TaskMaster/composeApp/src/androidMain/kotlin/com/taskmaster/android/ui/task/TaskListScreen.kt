package com.taskmaster.android.ui.task

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskmaster.android.ui.category.CategoryChip
import com.taskmaster.android.ui.category.CategoryListDialog
import com.taskmaster.android.ui.category.CreateCategoryDialog
import com.taskmaster.android.viewmodels.CategoryListViewModel
import com.taskmaster.android.viewmodels.TaskListViewModel
import com.taskmaster.domain.entities.Task

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    viewModel: TaskListViewModel,
    categoryViewModel: CategoryListViewModel,
    onNavigateToCreateTask: () -> Unit,
    onNavigateToEditTask: (Task) -> Unit,
    onSignOut: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categoryUiState by categoryViewModel.uiState.collectAsStateWithLifecycle()
    var showCreateCategoryDialog by remember { mutableStateOf(false) }
    var showCategoryListDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadTasks()
        if (categoryUiState.categories.isEmpty()) {
            categoryViewModel.loadCategories()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadTasks()
                if (categoryUiState.categories.isEmpty()) {
                    categoryViewModel.loadCategories()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks") },
                actions = {
                    IconButton(onClick = { showCategoryListDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Category,
                            contentDescription = "Manage Categories"
                        )
                    }
                    IconButton(onClick = onSignOut) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Sign Out"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNavigateToCreateTask) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Task"
                )
            }
        },
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Offline indicator banner
            if (uiState.isOffline) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudOff,
                            contentDescription = "Offline",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "You're offline",
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
            
            // Category filter chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // "All" category chip
                item {
                    CategoryChip(
                        category = null,
                        isSelected = uiState.selectedCategoryId == null,
                        onClick = { viewModel.setSelectedCategory(null) }
                    )
                }
                
                // Individual category chips
                items(categoryUiState.categories) { category ->
                    CategoryChip(
                        category = category,
                        isSelected = uiState.selectedCategoryId == category.id,
                        onClick = { viewModel.setSelectedCategory(category.id) }
                    )
                }
            }
            
            Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.error != null -> {
                    val error = uiState.error
                    Text(
                        text = error ?: "",
                        color = Color.Red,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.tasks) { task ->
                            val category = categoryUiState.categories.find { it.id == task.categoryId }
                            TaskItem(
                                task = task,
                                category = category,
                                onCheckedChange = { isChecked ->
                                    viewModel.updateTask(task.copy(isCompleted = isChecked))
                                },
                                onEdit = {
                                    onNavigateToEditTask(task)
                                },
                                onDelete = {
                                    viewModel.deleteTask(task.id)
                                }
                            )
                        }
                        if (uiState.isOperationLoading) {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                        uiState.error?.let { error ->
                            item {
                                Text(
                                    text = error,
                                    color = Color.Red,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }
    
    // Show Category List Dialog
    if (showCategoryListDialog) {
        CategoryListDialog(
            categories = categoryUiState.categories,
            onDismiss = { showCategoryListDialog = false },
            onCreateNew = {
                showCategoryListDialog = false
                showCreateCategoryDialog = true
            }
        )
    }

    // Show Create Category Dialog
    if (showCreateCategoryDialog) {
        CreateCategoryDialog(
            onDismiss = { showCreateCategoryDialog = false },
            onConfirm = { name, color ->
                categoryViewModel.createCategory(name, color)
                showCreateCategoryDialog = false
            }
        )
    }
}

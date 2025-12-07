package com.taskmaster.android.ui.task

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.taskmaster.android.utils.Validation
import com.taskmaster.android.viewmodels.CategoryListViewModel
import com.taskmaster.android.viewmodels.CreateTaskViewModel
import com.taskmaster.domain.entities.Task

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateTaskScreen(
    viewModel: CreateTaskViewModel,
    categoryViewModel: CategoryListViewModel,
    onNavigateToTaskList: () -> Unit,
    task: Task? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val categoryUiState by categoryViewModel.uiState.collectAsStateWithLifecycle()
    var title by remember { mutableStateOf(task?.title ?: "") }
    var description by remember { mutableStateOf(task?.description ?: "") }
    var selectedCategoryId by remember { mutableStateOf(task?.categoryId) }
    
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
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
    
    val isTitleValid = remember(title) { Validation.isValidTaskTitle(title) }
    val isDescriptionValid = remember(description) { Validation.isValidTaskDescription(description) }
    val isFormValid = isTitleValid && isDescriptionValid

    Column(
        modifier = modifier.padding(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            isError = !isTitleValid,
            modifier = Modifier.fillMaxWidth()
        )
        if (!isTitleValid) {
            Text(
                text = if (title.isEmpty()) "Title is required" else "Title must be 100 characters or less",
                color = Color.Red,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            isError = description.isNotBlank() && !isDescriptionValid,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        if (description.isNotBlank() && !isDescriptionValid) {
            Text(
                text = "Description must be 500 characters or less",
                color = Color.Red,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
        
        Text(
            text = "Category (Optional)",
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        )
        
        FlowRow(
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { selectedCategoryId = null },
                label = { Text("None") },
                modifier = Modifier.padding(end = 8.dp)
            )
            
            categoryUiState.categories.forEach { category ->
                FilterChip(
                    selected = selectedCategoryId == category.id,
                    onClick = { selectedCategoryId = category.id },
                    label = { Text(category.name) },
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        }
        
        Button(
            onClick = {
                if (task != null) {
                    viewModel.updateTask(task.copy(title = title, description = description, categoryId = selectedCategoryId))
                } else {
                    viewModel.createTask(title, description, selectedCategoryId)
                }
            },
            enabled = !uiState.isLoading && isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = androidx.compose.material3.MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (task != null) "Update" else "Save")
            }
        }
        uiState.error?.let {
            Text(
                text = it,
                color = Color.Red,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        LaunchedEffect(uiState.task) {
            uiState.task?.let {
                viewModel.resetState()
                onNavigateToTaskList()
            }
        }
    }
}

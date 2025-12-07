package com.taskmaster.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.domain.usecases.DeleteTaskUseCase
import com.taskmaster.domain.usecases.GetTasksUseCase
import com.taskmaster.domain.usecases.UpdateTaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val isOperationLoading: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false,
    val selectedCategoryId: String? = null
)

class TaskListViewModel(
    private val getTasksUseCase: GetTasksUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    fun loadTasks() {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) {
                _uiState.value = _uiState.value.copy(
                    error = "User not authenticated"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, error = null, isOffline = false)
            when (val result = getTasksUseCase(currentUser.id, _uiState.value.selectedCategoryId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        tasks = result.data
                    )
                }
                is Result.Error -> {
                    // Check if it's a network error (offline)
                    val isNetworkError = result.exception.message?.contains("network", ignoreCase = true) == true ||
                        result.exception.message?.contains("offline", ignoreCase = true) == true ||
                        result.exception.message?.contains("connect", ignoreCase = true) == true
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = if (isNetworkError) null else result.exception.message,
                        isOffline = isNetworkError
                    )
                }
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isOperationLoading = true, error = null)
            when (val result = updateTaskUseCase(task)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isOperationLoading = false)
                    loadTasks()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isOperationLoading = false,
                        error = result.exception.message ?: result.exception.toString()
                    )
                }
            }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isOperationLoading = true, error = null)
            when (val result = deleteTaskUseCase(taskId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(isOperationLoading = false)
                    loadTasks()
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isOperationLoading = false,
                        error = result.exception.message ?: result.exception.toString()
                    )
                }
            }
        }
    }

    fun setSelectedCategory(categoryId: String?) {
        _uiState.value = _uiState.value.copy(selectedCategoryId = categoryId)
        loadTasks()
    }
}

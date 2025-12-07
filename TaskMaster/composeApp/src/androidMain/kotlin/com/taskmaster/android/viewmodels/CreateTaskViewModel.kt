package com.taskmaster.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Task
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.domain.usecases.CreateTaskUseCase
import com.taskmaster.domain.usecases.UpdateTaskUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CreateTaskUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val task: Task? = null
)

class CreateTaskViewModel(
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CreateTaskUiState())
    val uiState: StateFlow<CreateTaskUiState> = _uiState.asStateFlow()

    fun createTask(title: String, description: String, categoryId: String? = null) {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) {
                _uiState.value = _uiState.value.copy(
                    error = "User not authenticated"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val task = Task(
                id = java.util.UUID.randomUUID().toString(),
                title = title,
                description = description,
                isCompleted = false,
                createdAt = System.currentTimeMillis(),
                userId = currentUser.id,
                categoryId = categoryId
            )
            when (val result = createTaskUseCase(task)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        task = result.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.message ?: result.exception.toString()
                    )
                }
            }
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = updateTaskUseCase(task)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        task = result.data
                    )
                }
                is Result.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = result.exception.message ?: result.exception.toString()
                    )
                }
            }
        }
    }

    fun resetState() {
        _uiState.value = CreateTaskUiState()
    }
}

package com.taskmaster.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.Category
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.domain.usecases.CreateCategoryUseCase
import com.taskmaster.domain.usecases.GetCategoriesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CategoryListUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class CategoryListViewModel(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val createCategoryUseCase: CreateCategoryUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CategoryListUiState())
    val uiState: StateFlow<CategoryListUiState> = _uiState.asStateFlow()

    fun loadCategories() {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) {
                _uiState.value = _uiState.value.copy(
                    error = "User not authenticated"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            when (val result = getCategoriesUseCase(currentUser.id)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        categories = result.data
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

    fun createCategory(name: String, color: String) {
        viewModelScope.launch {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) {
                _uiState.value = _uiState.value.copy(
                    error = "User not authenticated"
                )
                return@launch
            }

            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val category = Category(
                id = java.util.UUID.randomUUID().toString(),
                name = name,
                color = color,
                userId = currentUser.id
            )
            when (val result = createCategoryUseCase(category)) {
                is Result.Success -> {
                    val currentCategories = _uiState.value.categories
                    val newCategories = currentCategories + result.data
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        categories = newCategories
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
}

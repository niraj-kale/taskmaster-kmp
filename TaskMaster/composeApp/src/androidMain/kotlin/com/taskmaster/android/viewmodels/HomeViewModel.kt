package com.taskmaster.android.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taskmaster.core.utils.Result
import com.taskmaster.domain.entities.User
import com.taskmaster.domain.repositories.AuthRepository
import com.taskmaster.domain.usecases.SignOutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class HomeUiState(
    val user: User? = null
)

class HomeViewModel(
    private val signOutUseCase: SignOutUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        _uiState.value = HomeUiState(user = authRepository.getCurrentUser())
    }

    fun signOut() {
        viewModelScope.launch {
            signOutUseCase()
        }
    }
}

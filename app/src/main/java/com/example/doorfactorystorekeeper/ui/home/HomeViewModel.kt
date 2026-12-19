package com.example.doorfactorystorekeeper.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doorfactorystorekeeper.data.AuthRepository
import com.example.doorfactorystorekeeper.data.InventoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface HomeUiState {
    data object Loading : HomeUiState
    data class Success(
        val hasActiveSession: Boolean,
        val sessionId: Int? = null,
        val totalItems: Int = 0,
        val countedItems: Int = 0,
        val isStartingSession: Boolean = false // Флаг загрузки при создании новой сессии
    ) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val inventoryRepository: InventoryRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        checkActiveSession()
    }

    fun checkActiveSession() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            inventoryRepository.getActiveSession()
                .onSuccess { response ->
                    _uiState.value = HomeUiState.Success(
                        hasActiveSession = response.hasActiveSession,
                        sessionId = response.sessionId,
                        totalItems = response.totalItems,
                        countedItems = response.countedItems
                    )
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error(error.message ?: "Ошибка сети")
                }
        }
    }

    // НОВЫЙ МЕТОД: Создание новой сессии на сервере
    fun startNewSession() {
        val currentState = _uiState.value
        if (currentState is HomeUiState.Success) {
            _uiState.value = currentState.copy(isStartingSession = true)
        }

        viewModelScope.launch {
            inventoryRepository.startSession()
                .onSuccess { response ->
                    // После создания сессии перезапрашиваем статус (чтобы обновить UI)
                    checkActiveSession()
                }
                .onFailure { error ->
                    _uiState.value = HomeUiState.Error("Не удалось начать ревизию: ${error.message}")
                }
        }
    }
    fun logout(onLoggedOut: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onLoggedOut()
        }
    }
}
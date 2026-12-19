package com.example.doorfactorystorekeeper.ui.inventory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doorfactorystorekeeper.data.InventoryRepository
import com.example.doorfactorystorekeeper.data.local.room.InventoryItemEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventoryUiState(
    val isLoading: Boolean = true,
    val items: List<InventoryItemEntity> = emptyList(),
    val error: String? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null,
    val searchQuery: String = "",
    val selectedSection: String? = null,
    val selectedItemId: Int? = null,
    val localActualQuantities: Map<Int, String> = emptyMap()
)

@HiltViewModel
class InventoryViewModel @Inject constructor(
    private val repository: InventoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId: Int = savedStateHandle.get<String>("sessionId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow(InventoryUiState())
    val uiState: StateFlow<InventoryUiState> = _uiState.asStateFlow()

    init {
        loadSessionAndCache()
        observeRoom()
    }

    // 1. Скачиваем с сервера
    private fun loadSessionAndCache() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.downloadAndCacheSession(sessionId)
                .onSuccess {
                    _uiState.value = _uiState.value.copy(isLoading = false)
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Нет сети. Показаны сохраненные данные."
                    )
                }
        }
    }

    // 2. Слушаем Room
    private fun observeRoom() {
        repository.observeLocalItems(sessionId)
            .onEach { entities ->
                _uiState.value = _uiState.value.copy(items = entities)
            }
            .launchIn(viewModelScope)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun onSectionSelected(section: String?) {
        _uiState.value = _uiState.value.copy(selectedSection = section)
    }

    fun selectItem(itemId: Int) {
        _uiState.value = _uiState.value.copy(selectedItemId = itemId)
    }

    // 3. Ввод цифры (сразу пишем в Room)
    fun onQuantityChanged(itemId: Int, value: String) {
        // Разрешаем только цифры и точку/запятую
        if (value.isEmpty() || value.matches(Regex("^\\d*\\.?\\d*$")) || value.matches(Regex("^\\d*,?\\d*$"))) {

            // 1. Сразу сохраняем строку в UI, чтобы курсор не прыгал
            _uiState.value = _uiState.value.copy(
                localActualQuantities = _uiState.value.localActualQuantities + (itemId to value)
            )

            // 2. А в фоне отправляем число в Room (для оффлайн-режима)
            viewModelScope.launch {
                val doubleValue = value.replace(',', '.').toDoubleOrNull()
                repository.updateQuantityLocally(itemId, doubleValue)
            }
        }
    }

    // 4. Отправка на сервер
    fun syncData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true, syncMessage = null)

            repository.syncPendingItemsToServer(sessionId)
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isSyncing = false,
                        syncMessage = if (response.updatedCount > 0) "Сохранено: ${response.updatedCount} поз." else "Все данные сохранены"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(
                        isSyncing = false,
                        syncMessage = "Ошибка сети. Данные сохранены локально!"
                    )
                }
        }
    }
}
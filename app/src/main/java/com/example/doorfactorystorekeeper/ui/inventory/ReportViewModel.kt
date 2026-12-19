package com.example.doorfactorystorekeeper.ui.inventory

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doorfactorystorekeeper.data.InventoryRepository
import com.example.doorfactorystorekeeper.data.remote.dto.InventoryReportItem
import com.example.doorfactorystorekeeper.data.remote.dto.InventoryReportResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReportUiState(
    val isLoading: Boolean = true,
    val items: List<InventoryReportItem> = emptyList(),
    val selectedItemIds: Set<Int> = emptySet(), // Какие галочки стоят
    val error: String? = null,
    val isApplying: Boolean = false,
    val applyResult: String? = null,
    val totalItems: Int = 0,
    val countedItems: Int = 0,
    val totalSurplusAmount: Double = 0.0,
    val totalShortageAmount: Double = 0.0,
    val netDifferenceAmount: Double = 0.0,
    val fullReport: InventoryReportResponse? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val repository: InventoryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val sessionId: Int = savedStateHandle.get<String>("sessionId")?.toIntOrNull() ?: 0

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    init {
        loadReport()
    }

    fun loadReport() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            repository.getSessionReport(sessionId)
                .onSuccess { report ->
                    // По умолчанию ставим галочки только там, где есть расхождения (не "Match")
                    val initialSelected = report.items
                        .filter { it.status != "Match" && it.actualQuantity != null }
                        .map { it.itemId }
                        .toSet()

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        items = report.items,
                        selectedItemIds = initialSelected,
                        totalItems = report.totalItems,
                        countedItems = report.countedItems,
                        totalShortageAmount = report.totalShortageAmount,
                        totalSurplusAmount = report.totalSurplusAmount,
                        netDifferenceAmount = report.netDifferenceAmount,
                        fullReport = report
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(isLoading = false, error = err.message)
                }
        }
    }

    fun toggleSelection(itemId: Int) {
        val current = _uiState.value.selectedItemIds
        val newSelection = if (current.contains(itemId)) {
            current - itemId
        } else {
            current + itemId
        }
        _uiState.value = _uiState.value.copy(selectedItemIds = newSelection)
    }

    fun applyCorrections() {
        if (_uiState.value.selectedItemIds.isEmpty()) {
            _uiState.value = _uiState.value.copy(applyResult = "Выберите хотя бы одну позицию")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isApplying = true, applyResult = null)
            repository.applyCorrections(sessionId, _uiState.value.selectedItemIds.toList())
                .onSuccess { response ->
                    _uiState.value = _uiState.value.copy(
                        isApplying = false,
                        applyResult = "Успешно! Создано корректировок: ${response.movementsCreated}"
                    )
                }
                .onFailure { err ->
                    _uiState.value = _uiState.value.copy(
                        isApplying = false,
                        applyResult = "Ошибка: ${err.message}"
                    )
                }
        }
    }
}
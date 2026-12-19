package com.example.doorfactorystorekeeper.ui.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.doorfactorystorekeeper.data.local.room.InventoryItemEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(
    onBack: () -> Unit,
    onFinishCounting: () -> Unit,
    viewModel: InventoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Определяем, планшет у нас или телефон (порог 600dp)
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    // Фильтрация
    val filteredItems = remember(uiState.searchQuery, uiState.selectedSection, uiState.items) {
        uiState.items.filter { item ->
            val matchesSearch = uiState.searchQuery.isBlank() ||
                    item.materialName.contains(uiState.searchQuery, ignoreCase = true) ||
                    (item.article?.contains(uiState.searchQuery, ignoreCase = true) == true)

            val matchesSection = uiState.selectedSection == null ||
                    item.warehouseSectionName == uiState.selectedSection

            matchesSearch && matchesSection
        }
    }

    // Автовыбор первого элемента на планшете
    LaunchedEffect(isTablet, filteredItems) {
        if (isTablet && uiState.selectedItemId == null && filteredItems.isNotEmpty()) {
            viewModel.selectItem(filteredItems.first().itemId)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ревизия") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", style = MaterialTheme.typography.headlineMedium)
                    }
                },
                actions = {
                    TextButton(onClick = {
                        viewModel.syncData()
                        onFinishCounting()
                    }) {
                        Text("К отчёту →", color = MaterialTheme.colorScheme.primary)
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (uiState.syncMessage != null) {
                        Text(
                            text = uiState.syncMessage!!,
                            color = if (uiState.syncMessage!!.startsWith("Ошибка")) MaterialTheme.colorScheme.error else Color(0xFF4CAF50),
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Button(
                        onClick = { viewModel.syncData() },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !uiState.isSyncing
                    ) {
                        if (uiState.isSyncing) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Сохранить прогресс")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // Верхняя панель поиска и фильтров
            SearchAndFilters(
                searchQuery = uiState.searchQuery,
                onSearchChange = { viewModel.onSearchQueryChanged(it) },
                sections = remember(uiState.items) {
                    listOf<String?>(null) + uiState.items.mapNotNull { it.warehouseSectionName }.distinct().sorted()
                },
                selectedSection = uiState.selectedSection,
                onSectionSelect = { viewModel.onSectionSelected(it) }
            )

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.error != null && uiState.items.isEmpty()) {
                Text(
                    "Ошибка: ${uiState.error}",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp)
                )
            } else {
                if (isTablet) {
                    // ПЛАНШЕТ (Две панели)
                    Row(modifier = Modifier.fillMaxSize()) {
                        // Левая панель - список
                        LazyColumn(
                            modifier = Modifier.weight(0.4f).fillMaxHeight(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredItems, key = { it.itemId }) { item ->
                                TabletListItem(
                                    item = item,
                                    isSelected = uiState.selectedItemId == item.itemId,
                                    onClick = { viewModel.selectItem(item.itemId) }
                                )
                            }
                        }

                        Divider(modifier = Modifier.fillMaxHeight().width(1.dp))

                        // Правая панель - карточка
                        val selectedItem = filteredItems.find { it.itemId == uiState.selectedItemId }
                        if (selectedItem != null) {
                            // Берем значение из временного кэша, либо из Room (отрезая .0)
                            val localQty = uiState.localActualQuantities[selectedItem.itemId]
                                ?: selectedItem.actualQuantity?.toString()?.removeSuffix(".0")
                                ?: ""

                            InventoryItemCard(
                                item = selectedItem,
                                quantity = localQty,
                                onQuantityChange = { viewModel.onQuantityChanged(selectedItem.itemId, it) },
                                modifier = Modifier.weight(0.6f).padding(16.dp)
                            )
                        } else {
                            Box(modifier = Modifier.weight(0.6f), contentAlignment = Alignment.Center) {
                                Text("Выберите материал из списка", color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                } else {
                    // ТЕЛЕФОН (Одна панель)
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(filteredItems, key = { it.itemId }) { item ->
                            // Берем значение из временного кэша, либо из Room (отрезая .0)
                            val localQty = uiState.localActualQuantities[item.itemId]
                                ?: item.actualQuantity?.toString()?.removeSuffix(".0")
                                ?: ""

                            InventoryItemCard(
                                item = item,
                                quantity = localQty,
                                onQuantityChange = { viewModel.onQuantityChanged(item.itemId, it) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchAndFilters(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    sections: List<String?>,
    selectedSection: String?,
    onSectionSelect: (String?) -> Unit
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        label = { Text("Поиск по названию или артикулу") },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        singleLine = true
    )

    if (sections.size > 1) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(sections.size) { index ->
                val section = sections[index]
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { onSectionSelect(section) },
                    label = { Text(section ?: "Все") }
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun InventoryItemCard(
    item: InventoryItemEntity,
    quantity: String,
    onQuantityChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.materialName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (item.article != null) {
                Text(text = "Арт: ${item.article}", style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (item.warehouseSectionName != null || item.storageLocation != null) {
                Text(
                    text = "📍 ${item.warehouseSectionName ?: ""} ${item.storageLocation ?: ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("В системе:", style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = "${item.expectedQuantity.toString().removeSuffix(".0")} ${item.unitShortName ?: ""}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                OutlinedTextField(
                    value = quantity,
                    onValueChange = onQuantityChange,
                    label = { Text("Посчитано") },
                    modifier = Modifier.width(160.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        }
    }
}

@Composable
fun TabletListItem(
    item: InventoryItemEntity,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = bgColor)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = item.materialName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            Text(text = "Арт: ${item.article ?: "-"}", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Место: ${item.warehouseSectionName ?: "Не указано"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
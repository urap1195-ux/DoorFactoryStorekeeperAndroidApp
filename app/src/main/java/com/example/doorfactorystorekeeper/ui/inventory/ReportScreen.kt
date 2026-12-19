package com.example.doorfactorystorekeeper.ui.inventory

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    onFinish: () -> Unit,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current // Контекст для FileProvider

    // Автоматический выход после успешного применения
    LaunchedEffect(uiState.applyResult) {
        if (uiState.applyResult?.startsWith("Успешно") == true) {
            kotlinx.coroutines.delay(2000)
            onFinish()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Отчёт по ревизии") },
                actions = {
                    // Кнопка "Поделиться" (PDF)
                    IconButton(
                        onClick = {
                            val report = uiState.fullReport
                            if (report != null) {
                                // 1. Генерируем PDF
                                val pdfFile = PdfGenerator.generateReportPdf(context, report)

                                // 2. Получаем безопасный URI через FileProvider
                                val pdfUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    pdfFile
                                )

                                // 3. Открываем системное окно "Поделиться"
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, pdfUri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Отправить акт ревизии"))
                            }
                        },
                        enabled = uiState.fullReport != null // Кнопка активна, только когда данные загружены
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Поделиться PDF",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (uiState.applyResult != null) {
                        Text(
                            text = uiState.applyResult!!,
                            color = if (uiState.applyResult!!.startsWith("Успешно")) Color(0xFF4CAF50) else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    Button(
                        onClick = { viewModel.applyCorrections() },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !uiState.isApplying && uiState.selectedItemIds.isNotEmpty()
                    ) {
                        if (uiState.isApplying) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Text("Применить выбранные (${uiState.selectedItemIds.size})")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Text("Ошибка: ${uiState.error}", color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // СВОДКА (добавляем как первый элемент списка)
                    item {
                        ReportSummaryCard(
                            totalItems = uiState.totalItems,
                            countedItems = uiState.countedItems,
                            totalSurplus = uiState.totalSurplusAmount,
                            totalShortage = uiState.totalShortageAmount,
                            netDifference = uiState.netDifferenceAmount
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    items(uiState.items, key = { it.itemId }) { item ->
                        ReportItemCard(
                            item = item,
                            isSelected = uiState.selectedItemIds.contains(item.itemId),
                            onToggle = { viewModel.toggleSelection(item.itemId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportSummaryCard(
    totalItems: Int,
    countedItems: Int,
    totalSurplus: Double,
    totalShortage: Double,
    netDifference: Double
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Сводка по ревизии", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Посчитано: $countedItems из $totalItems позиций")
            Spacer(modifier = Modifier.height(8.dp))

            val format = "%,.2f"

            Text(
                text = "Излишки: ${String.format(Locale.getDefault(), format, totalSurplus)} ₽",
                color = Color(0xFF2196F3),
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Недостачи: ${String.format(Locale.getDefault(), format, totalShortage)} ₽",
                color = Color(0xFFF44336),
                fontWeight = FontWeight.Bold
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            val netColor = if (netDifference >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            Text(
                text = "Чистое расхождение: ${String.format(Locale.getDefault(), format, netDifference)} ₽",
                color = netColor,
                fontWeight = FontWeight.ExtraBold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun ReportItemCard(
    item: com.example.doorfactorystorekeeper.data.remote.dto.InventoryReportItem,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    val statusColor = when (item.status) {
        "Surplus" -> Color(0xFF2196F3)
        "Shortage" -> Color(0xFFF44336)
        "Match" -> Color(0xFF4CAF50)
        else -> Color.Gray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
                enabled = item.actualQuantity != null
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.materialName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Было: ${item.expectedQuantity.toString().removeSuffix(".0")} | Стало: ${item.actualQuantity?.toString()?.removeSuffix(".0") ?: "-"}", style = MaterialTheme.typography.bodyMedium)

                if (item.difference != null && item.difference != 0.0) {
                    val sign = if (item.difference > 0) "+" else ""
                    Text(
                        text = "Расхождение: $sign${item.difference.toString().removeSuffix(".0")} ${item.unitShortName ?: ""}",
                        color = statusColor,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else if (item.status == "Match") {
                    Text("Совпадает", color = statusColor, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
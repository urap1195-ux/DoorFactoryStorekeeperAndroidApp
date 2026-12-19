package com.example.doorfactorystorekeeper.ui.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("История ревизий") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Text("←", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.error != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Ошибка: ${uiState.error}", color = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadHistory() }) {
                        Text("Повторить")
                    }
                }
            } else if (uiState.history.isEmpty()) {
                Text("История пуста", modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.history, key = { it.sessionId }) { session ->
                        HistoryCard(session)
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryCard(session: com.example.doorfactorystorekeeper.data.remote.dto.SessionHistoryDto) {
    // Форматируем дату из ISO строки в читаемый вид
    val formattedDate = try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        parser.timeZone = TimeZone.getTimeZone("UTC")
        val date = parser.parse(session.startedAt)
        val formatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        formatter.format(date!!)
    } catch (e: Exception) {
        session.startedAt
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Ревизия #${session.sessionId}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = if (session.status == "Completed") "Завершена" else "Отменена",
                    color = if (session.status == "Completed") Color(0xFF4CAF50) else Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(text = "Дата: $formattedDate", style = MaterialTheme.typography.bodySmall)
            Text(text = "Сотрудник: ${session.employeeName ?: "Неизвестен"}", style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Посчитано: ${session.countedItems} из ${session.totalItems}")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Излишки: ${session.surplusCount}", color = Color(0xFF2196F3))
                Text(text = "Недостачи: ${session.shortageCount}", color = Color(0xFFF44336))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            val netColor = if (session.netDifferenceAmount >= 0) Color(0xFF4CAF50) else Color(0xFFF44336)
            Text(
                text = "Расхождение: ${String.format(Locale.getDefault(), "%,.2f", session.netDifferenceAmount)} ₽",
                color = netColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
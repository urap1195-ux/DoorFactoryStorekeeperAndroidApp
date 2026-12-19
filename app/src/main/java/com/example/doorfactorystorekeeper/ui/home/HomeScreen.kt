package com.example.doorfactorystorekeeper.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSessionReady: (Int) -> Unit,
    onLogoutClick: () -> Unit,
    onHistoryClick: () -> Unit,// <--- Новый параметр для навигации
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Главный экран") },
                actions = {
                    // Кнопка "Выход"
                    TextButton(onClick = {
                        viewModel.logout(onLoggedOut = onLogoutClick)
                    }) {
                        Text("Выйти", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (val state = uiState) {
                is HomeUiState.Loading -> CircularProgressIndicator()

                is HomeUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Ошибка: ${state.message}", color = MaterialTheme.colorScheme.error)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.checkActiveSession() }) {
                            Text("Повторить")
                        }
                    }
                }

                is HomeUiState.Success -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Добро пожаловать!",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(32.dp))

                        if (state.hasActiveSession) {
                            Text("У вас есть незавершенная ревизия")
                            Text("Посчитано ${state.countedItems} из ${state.totalItems}")
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { onSessionReady(state.sessionId!!) },
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("Продолжить ревизию")
                            }
                        } else {
                            Text("Активных ревизий нет")
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.startNewSession() },
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                enabled = !state.isStartingSession
                            ) {
                                if (state.isStartingSession) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                                } else {
                                    Text("Начать новую ревизию")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        OutlinedButton(
                            onClick = onHistoryClick,
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("История ревизий")
                        }
                    }
                }
            }
        }
    }
}
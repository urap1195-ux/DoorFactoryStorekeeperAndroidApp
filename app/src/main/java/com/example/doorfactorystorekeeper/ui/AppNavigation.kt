package com.example.doorfactorystorekeeper.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.doorfactorystorekeeper.data.local.SessionManager
import com.example.doorfactorystorekeeper.ui.history.HistoryScreen
import com.example.doorfactorystorekeeper.ui.home.HomeScreen
import com.example.doorfactorystorekeeper.ui.inventory.InventoryScreen
import com.example.doorfactorystorekeeper.ui.inventory.ReportScreen
import com.example.doorfactorystorekeeper.ui.login.LoginScreen

@Composable
fun AppNavigation(sessionManager: SessionManager) {
    val navController = rememberNavController()

    // Слушаем сигнал о том, что токен протух (401)
    LaunchedEffect(Unit) {
        sessionManager.sessionExpired.collect {
            // Перекидываем на логин и очищаем весь стек
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }

        composable("home") {
            HomeScreen(
                onSessionReady = { sessionId ->
                    navController.navigate("session/$sessionId")
                },
                onLogoutClick = {
                    navController.navigate("login") { popUpTo(0) { inclusive = true } }
                },
                onHistoryClick = {
                    navController.navigate("history")
                }
            )
        }

        composable(
            route = "session/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) { backStackEntry ->
            val sessionId = backStackEntry.arguments?.getString("sessionId")
            InventoryScreen(
                onBack = { navController.popBackStack() },
                onFinishCounting = { navController.navigate("report/$sessionId") }
            )
        }

        composable(
            route = "report/{sessionId}",
            arguments = listOf(navArgument("sessionId") { type = NavType.StringType })
        ) {
            ReportScreen(
                onFinish = {
                    navController.navigate("home") {
                        popUpTo("home") { inclusive = true }
                    }
                }
            )
        }

        composable("history") {
            HistoryScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
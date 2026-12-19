package com.example.doorfactorystorekeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import com.example.doorfactorystorekeeper.data.local.SessionManager
import com.example.doorfactorystorekeeper.ui.AppNavigation
import com.example.doorfactorystorekeeper.ui.theme.DoorFactoryStorekeeperTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DoorFactoryStorekeeperTheme() {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Передаем менеджер сессий в навигацию
                    AppNavigation(sessionManager = sessionManager)
                }
            }
        }
    }
}
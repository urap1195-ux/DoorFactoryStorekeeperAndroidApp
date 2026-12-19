package com.example.doorfactorystorekeeper.data.local

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor() {
    // Поток событий: если испускает true, значит пользователя нужно выкинуть на логин
    private val _sessionExpired = MutableSharedFlow<Boolean>()
    val sessionExpired: SharedFlow<Boolean> = _sessionExpired

    suspend fun notifySessionExpired() {
        _sessionExpired.emit(true)
    }
}
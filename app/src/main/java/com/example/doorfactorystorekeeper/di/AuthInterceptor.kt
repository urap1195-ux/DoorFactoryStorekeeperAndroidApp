package com.example.doorfactorystorekeeper.di

import com.example.doorfactorystorekeeper.data.local.SessionManager
import com.example.doorfactorystorekeeper.data.local.TokenDataStore
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor(
    private val tokenDataStore: TokenDataStore,
    private val sessionManager: SessionManager
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = runBlocking { tokenDataStore.getToken() }

        val newRequest = if (!token.isNullOrEmpty()) {
            request.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            request
        }

        val response = chain.proceed(newRequest)

        // ЕСЛИ СЕРВЕР ВЕРНУЛ 401 (Токен протух или неверный)
        if (response.code == 401) {
            runBlocking {
                tokenDataStore.clear() // Очищаем токен
                sessionManager.notifySessionExpired() // Отправляем сигнал в UI
            }
        }

        return response
    }
}
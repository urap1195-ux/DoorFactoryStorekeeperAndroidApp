package com.example.doorfactorystorekeeper.data

import com.example.doorfactorystorekeeper.data.local.TokenDataStore
import com.example.doorfactorystorekeeper.data.remote.ApiService
import com.example.doorfactorystorekeeper.data.remote.dto.LoginRequest
import com.example.doorfactorystorekeeper.data.remote.dto.LoginResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: ApiService,
    private val tokenDataStore: TokenDataStore
) {
    suspend fun login(username: String, password: String): Result<LoginResponse> {
        return try {
            // 1. Стучимся на сервер
            val response = apiService.login(LoginRequest(username, password))

            // 2. Если сервер ответил успешно, сохраняем токен
            tokenDataStore.saveToken(response.token)

            // 3. Возвращаем успешный результат
            Result.success(response)
        } catch (e: Exception) {
            // Если произошла ошибка (нет интернета, неверный пароль), возвращаем её
            Result.failure(e)
        }
    }

    suspend fun logout() {
        tokenDataStore.clear()
    }
}
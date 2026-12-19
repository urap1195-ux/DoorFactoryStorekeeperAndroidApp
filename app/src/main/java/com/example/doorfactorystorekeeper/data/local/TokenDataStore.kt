package com.example.doorfactorystorekeeper.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Создаем хранилище DataStore (оно будет лежать в файле user_prefs)
val Context.dataStore by preferencesDataStore(name = "user_prefs")

class TokenDataStore(private val context: Context) {
    // Ключ, по которому мы будем сохранять токен
    private val TOKEN_KEY = stringPreferencesKey("jwt_token")

    // Сохранить токен
    suspend fun saveToken(token: String) {
        context.dataStore.edit { prefs ->
            prefs[TOKEN_KEY] = token
        }
    }

    // Получить токен (вернет null, если его еще нет)
    suspend fun getToken(): String? {
        return context.dataStore.data.map { it[TOKEN_KEY] }.first()
    }

    // Очистить токен (для выхода из аккаунта)
    suspend fun clear() {
        context.dataStore.edit { it.clear() }
    }
}
package com.example.doorfactorystorekeeper.data.local.room

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    // Получить все материалы сессии (Flow обновляет экран автоматически)
    @Query("SELECT * FROM inventory_items WHERE sessionId = :sessionId")
    fun getItemsForSession(sessionId: Int): Flow<List<InventoryItemEntity>>

    // Сохранить список, скачанный с сервера
    @Upsert
    suspend fun upsertItems(items: List<InventoryItemEntity>)

    // Обновить количество при вводе
    @Query("UPDATE inventory_items SET actualQuantity = :quantity, isSynced = 0 WHERE itemId = :itemId")
    suspend fun updateQuantity(itemId: Int, quantity: Double?)

    // Получить всё, что не отправлено на сервер
    @Query("SELECT * FROM inventory_items WHERE isSynced = 0 AND actualQuantity IS NOT NULL")
    suspend fun getUnsyncedItems(): List<InventoryItemEntity>

    // Пометить как отправленные
    @Query("UPDATE inventory_items SET isSynced = 1 WHERE itemId IN (:itemIds)")
    suspend fun markAsSynced(itemIds: List<Int>)
}
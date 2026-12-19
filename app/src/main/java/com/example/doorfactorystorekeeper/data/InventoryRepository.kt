package com.example.doorfactorystorekeeper.data

import com.example.doorfactorystorekeeper.data.local.room.InventoryDao
import com.example.doorfactorystorekeeper.data.local.room.InventoryItemEntity
import com.example.doorfactorystorekeeper.data.remote.ApiService
import com.example.doorfactorystorekeeper.data.remote.dto.*
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InventoryRepository @Inject constructor(
    private val apiService: ApiService,
    private val inventoryDao: InventoryDao
) {
    // 1. Скачиваем с сервера и сохраняем в Room
    suspend fun downloadAndCacheSession(sessionId: Int): Result<Unit> {
        return try {
            val report = apiService.getSessionReport(sessionId)
            val entities = report.items.map { item ->
                InventoryItemEntity(
                    itemId = item.itemId,
                    sessionId = report.sessionId,
                    materialName = item.materialName,
                    article = item.article,
                    unitShortName = item.unitShortName,
                    warehouseSectionName = item.warehouseSectionName,
                    storageLocation = item.storageLocation,
                    expectedQuantity = item.expectedQuantity,
                    actualQuantity = item.actualQuantity,
                    isSynced = true
                )
            }
            inventoryDao.upsertItems(entities)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. Наблюдаем за локальной базой (UI обновляется автоматически)
    fun observeLocalItems(sessionId: Int): Flow<List<InventoryItemEntity>> {
        return inventoryDao.getItemsForSession(sessionId)
    }

    // 3. Сохраняем введенную цифру в локальную БД
    suspend fun updateQuantityLocally(itemId: Int, quantity: Double?) {
        inventoryDao.updateQuantity(itemId, quantity)
    }

    // 4. Синхронизация с сервером (берем всё, что накопилось в Room)
    suspend fun syncPendingItemsToServer(sessionId: Int): Result<SyncResponse> {
        return try {
            val unsyncedItems = inventoryDao.getUnsyncedItems()
            if (unsyncedItems.isEmpty()) {
                return Result.success(SyncResponse(0, 0, 0))
            }

            val syncRequest = SyncRequest(
                items = unsyncedItems.map {
                    SyncItemDto(itemId = it.itemId, actualQuantity = it.actualQuantity ?: 0.0)
                }
            )

            val response = apiService.syncCounts(sessionId, syncRequest)
            val syncedIds = unsyncedItems.map { it.itemId }
            inventoryDao.markAsSynced(syncedIds)

            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Старые методы
    suspend fun getActiveSession(): Result<ActiveSessionResponse> {
        return try { Result.success(apiService.getActiveSession()) } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun startSession(): Result<StartSessionResponse> {
        return try {
            Result.success(apiService.startSession(StartSessionRequest(startNew = true, notes = "Ревизия с Android")))
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getHistory(): Result<List<SessionHistoryDto>> {
        return try { Result.success(apiService.getHistory()) } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun applyCorrections(sessionId: Int, itemIds: List<Int>): Result<ApplyResponse> {
        return try { Result.success(apiService.applyCorrections(sessionId, ApplyRequest(itemIds))) } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun getSessionReport(sessionId: Int): Result<InventoryReportResponse> {
        return try {
            Result.success(apiService.getSessionReport(sessionId))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
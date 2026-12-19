@file:OptIn(InternalSerializationApi::class)

package com.example.doorfactorystorekeeper.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class StartSessionRequest(
    val startNew: Boolean,
    val notes: String? = null
)

@Serializable
data class InventoryItemDto(
    val itemId: Int,
    val materialVariantId: Int,
    val materialName: String,
    val article: String?,
    val specification: String?,
    val materialTypeName: String?,
    val categoryName: String?,
    val unitShortName: String?,
    val warehouseSectionName: String?,
    val storageLocation: String?,
    val expectedQuantity: Double,
    val currentStockQuantity: Double,
    val minStockQuantity: Int?,
    val actualQuantity: Double?,
    val countedAt: String?,
    val notes: String?
)

@Serializable
data class StartSessionResponse(
    val sessionId: Int,
    val startedAt: String,
    val status: String,
    val reusedExisting: Boolean,
    val totalItems: Int,
    val countedItems: Int,
    val items: List<InventoryItemDto>
)

@Serializable
data class SyncItemDto(
    val itemId: Int,
    val actualQuantity: Double,
    val notes: String? = null
)

@Serializable
data class SyncRequest(
    val items: List<SyncItemDto>
)

@Serializable
data class SyncResponse(
    val updatedCount: Int,
    val totalItems: Int,
    val countedItems: Int
)

@Serializable
data class ActiveSessionResponse(
    val hasActiveSession: Boolean,
    val sessionId: Int?,
    val startedAt: String?,
    val totalItems: Int,
    val countedItems: Int
)
@Serializable
data class InventoryReportItem(
    val itemId: Int,
    val materialVariantId: Int,
    val materialName: String,
    val article: String?,
    val unitShortName: String?,
    val warehouseSectionName: String?,
    val storageLocation: String?,
    val expectedQuantity: Double,
    val actualQuantity: Double?,
    val difference: Double?,
    val status: String,
    val notes: String?
)

@Serializable
data class InventoryReportResponse(
    val sessionId: Int,
    val startedAt: String,
    val completedAt: String? = null,
    val status: String,
    val employeeName: String? = null,
    val totalItems: Int,
    val countedItems: Int,
    val notCountedItems: Int,
    val matchCount: Int,
    val surplusCount: Int,
    val shortageCount: Int,
    val criticalCount: Int,
    val totalSurplusAmount: Double,
    val totalShortageAmount: Double,
    val netDifferenceAmount: Double,
    val items: List<InventoryReportItem>
)
@Serializable
data class ApplyRequest(
    val itemIds: List<Int>
)

@Serializable
data class ApplyResponse(
    val sessionId: Int,
    val status: String,
    val appliedCount: Int,
    val movementsCreated: Int,
    val skippedZeroDiff: Int
)
@Serializable
data class SessionHistoryDto(
    val sessionId: Int,
    val startedAt: String,
    val completedAt: String?,
    val status: String,
    val employeeName: String?,
    val totalItems: Int,
    val countedItems: Int,
    val surplusCount: Int,
    val shortageCount: Int,
    val netDifferenceAmount: Double
)
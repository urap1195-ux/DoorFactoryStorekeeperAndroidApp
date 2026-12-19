package com.example.doorfactorystorekeeper.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey val itemId: Int,
    val sessionId: Int,
    val materialName: String,
    val article: String?,
    val unitShortName: String?,
    val warehouseSectionName: String?,
    val storageLocation: String?,
    val expectedQuantity: Double,
    val actualQuantity: Double?,
    val isSynced: Boolean = false
)
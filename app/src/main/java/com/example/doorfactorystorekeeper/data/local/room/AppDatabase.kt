package com.example.doorfactorystorekeeper.data.local.room

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [InventoryItemEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun inventoryDao(): InventoryDao
}
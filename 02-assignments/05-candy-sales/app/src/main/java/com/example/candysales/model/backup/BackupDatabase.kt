package com.example.candysales.model.backup

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [CustomerEntity::class, ProductEntity::class, OrderEntity::class, OrderItemEntity::class],
    version = 1
)
abstract class BackupDatabase : RoomDatabase() {
    abstract fun backupDao(): BackupDao

    companion object {
        const val DB_NAME = "candy_sales_backup"
    }
}

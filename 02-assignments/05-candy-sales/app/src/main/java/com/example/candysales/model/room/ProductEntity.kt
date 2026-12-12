package com.example.candysales.model.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey
    val candyId: String,
    val candyType: String,
    val flavorStrength: String,
    val texture: String,
    val packagingType: String,
    val price: Double,
    val forExport: Boolean
)

package com.example.candysales.model.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey
    val orderId: String,
    val customerCnpj: String,
    val orderDate: String
)

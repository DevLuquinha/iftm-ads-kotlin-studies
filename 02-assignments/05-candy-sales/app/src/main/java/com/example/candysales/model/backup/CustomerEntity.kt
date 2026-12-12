package com.example.candysales.model.backup

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey
    val cnpj: String,
    val name: String,
    val phone: String,
    val address: String,
    val instagram: String,
    val whatsapp: String
)

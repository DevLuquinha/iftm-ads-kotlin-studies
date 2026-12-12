package com.example.candysales.model.firestore

data class OrderItem(
    var candyId: String = "",
    var candyType: String = "",
    var quantity: Int = 0,
    var unitPrice: Double = 0.0
)

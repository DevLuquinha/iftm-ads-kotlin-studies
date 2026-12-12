package com.example.candysales.model.firestore

data class Product(
    var candyId: String = "",
    var candyType: String = "",
    var flavorStrength: String = "",
    var texture: String = "",
    var packagingType: String = "",
    var price: Double = 0.0,
    var forExport: Boolean = false
)
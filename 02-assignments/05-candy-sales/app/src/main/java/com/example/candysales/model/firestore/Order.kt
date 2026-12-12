package com.example.candysales.model.firestore

data class Order(
    var orderId: String = "",
    var customerCnpj: String = "",
    var orderDate: String = "",
    var items: List<OrderItem> = listOf()
)

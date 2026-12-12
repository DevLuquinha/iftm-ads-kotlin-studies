package com.example.candysales.model

data class Order(
    var orderId: String = "",
    var customerCnpj: String = "",
    var orderDate: String = "",
    var items: List<OrderItem> = listOf()
)

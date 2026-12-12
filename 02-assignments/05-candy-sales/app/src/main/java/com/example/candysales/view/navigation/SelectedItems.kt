package com.example.candysales.view.navigation

import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.firestore.Product

object SelectedCustomer {
    var customer: Customer? = null
}

object SelectedProduct {
    var product: Product? = null
}

object SelectedOrder {
    var order: Order? = null
}

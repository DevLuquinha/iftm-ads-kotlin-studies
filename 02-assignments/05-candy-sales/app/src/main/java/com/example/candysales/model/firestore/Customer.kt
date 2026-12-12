package com.example.candysales.model.firestore

data class Customer(
    var cnpj: String = "",
    var name: String = "",
    var phone: String = "",
    var address: String = "",
    var instagram: String = "",
    var whatsapp: String = ""
)
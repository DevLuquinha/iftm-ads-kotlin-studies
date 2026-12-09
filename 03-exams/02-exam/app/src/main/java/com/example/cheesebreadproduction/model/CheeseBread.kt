package com.example.cheesebreadproduction.model

data class CheeseBread(
    var cheeseBreadId: String = "",
    var name: String = "",
    var type: String = "",
    var aroma: Int = 0,
    var appearance: Int = 0,
    var regularShape: Int = 0,
    var flavor: Int = 0,
    var price: Double = 0.0,
    var branchId: String = ""
)
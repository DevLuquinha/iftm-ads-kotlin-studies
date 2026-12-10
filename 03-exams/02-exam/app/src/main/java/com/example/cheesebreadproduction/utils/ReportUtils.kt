package com.example.cheesebreadproduction.utils

import com.example.cheesebreadproduction.model.CheeseBread

class ReportUtils {
    companion object {
        fun mostExpensive(cheeseBreads: List<CheeseBread>): List<CheeseBread> {
            val mostExpensivePrice = cheeseBreads.maxOfOrNull {
                it.price
            }

            val mostExpensiveCheeseBreads = cheeseBreads.filter {
                it.price == mostExpensivePrice
            }

            return mostExpensiveCheeseBreads
        }
    }
}
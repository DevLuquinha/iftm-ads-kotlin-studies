package com.example.cheesebreadproduction.utils

import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.CheeseBread

class ReportUtils {
    companion object {
        fun mostExpensive(cheeseBreads: List<CheeseBread>): List<CheeseBread> {
            val mostExpensivePrice = cheeseBreads.maxOfOrNull {
                it.price
            }

            return cheeseBreads.filter {
                it.price == mostExpensivePrice
            }
        }

        fun mostAromatic(cheeseBreads: List<CheeseBread>): List<CheeseBread> {
            val mostAromatic = cheeseBreads.maxOfOrNull {
                it.aroma
            }

            return cheeseBreads.filter {
                it.aroma == mostAromatic
            }
        }

        fun sortedByFlavor(cheeseBreads: List<CheeseBread>): List<CheeseBread> {
            return cheeseBreads.sortedByDescending {
                it.flavor
            }
        }

        fun averagePriceOfBranch(cheeseBreads: List<CheeseBread>, branchId: String): Double? {
            val cheeseBreadsWithBranchId = cheeseBreads.filter {
                it.branchId == branchId
            }

            if (cheeseBreadsWithBranchId.isEmpty()) {
                return null
            }

            return cheeseBreadsWithBranchId.map { it.price }.average()
        }
    }
}
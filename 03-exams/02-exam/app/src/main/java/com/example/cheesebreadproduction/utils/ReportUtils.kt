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

        fun branchesWithMostPoorAppearance(
            cheeseBreads: List<CheeseBread>, branches: List<Branch>
        ): List<Branch> {
            var maxBreadsCount = 0

            branches.forEach { branch ->
                val breadsCount = cheeseBreads.count { cheeseBread ->
                    cheeseBread.branchId == branch.branchId && cheeseBread.appearance <= 2
                }

                if (breadsCount > maxBreadsCount) {
                    maxBreadsCount = breadsCount
                }
            }

            if (maxBreadsCount == 0) {
                return emptyList()
            }

            return branches.filter { branch ->
                val breadsCount = cheeseBreads.count { cheeseBread ->
                    cheeseBread.branchId == branch.branchId && cheeseBread.appearance <= 2
                }

                breadsCount == maxBreadsCount
            }
        }
    }
}
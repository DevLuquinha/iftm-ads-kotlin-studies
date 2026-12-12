package com.example.candysales.utils

import com.example.candysales.model.firestore.Customer
import com.example.candysales.model.firestore.Order
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@OptIn(ExperimentalTime::class)
class ReportUtils {
    companion object {
        fun orderTotal(order: Order): Double {
            return order.items.sumOf {
                it.quantity * it.unitPrice
            }
        }

        fun ordersSince(orders: List<Order>, limit: Instant): List<Order> {
            return orders.filter {
                DateUtils.toInstant(it.orderDate) > limit
            }
        }

        fun customersWhoBoughtType(
            orders: List<Order>,
            customers: List<Customer>,
            candyType: String
        ): List<Customer> {
            val recentOrders = ordersSince(orders, DateUtils.daysAgo(30))

            val buyers = recentOrders
                .filter { order -> order.items.any { it.candyType == candyType } }
                .map { it.customerCnpj }
                .toSet()

            return customers.filter {
                it.cnpj in buyers
            }
        }

        fun topBuyersByValue(orders: List<Order>, customers: List<Customer>): Pair<List<Customer>, Double> {
            val recentOrders = ordersSince(orders, DateUtils.daysAgo(30))

            val totals = mutableMapOf<String, Double>()
            for (order in recentOrders) {
                totals[order.customerCnpj] = (totals[order.customerCnpj] ?: 0.0) + orderTotal(order)
            }

            if (totals.isEmpty()) {
                return Pair(listOf(), 0.0)
            }

            val highestTotal = totals.values.max()
            val topBuyers = customers.filter {
                totals[it.cnpj] == highestTotal
            }

            return Pair(topBuyers, highestTotal)
        }

        fun topBuyersByQuantity(orders: List<Order>, customers: List<Customer>): Pair<List<Customer>, Int> {
            val recentOrders = ordersSince(orders, DateUtils.daysAgo(30))

            val quantities = mutableMapOf<String, Int>()
            for (order in recentOrders) {
                val orderQuantity = order.items.sumOf { it.quantity }
                quantities[order.customerCnpj] = (quantities[order.customerCnpj] ?: 0) + orderQuantity
            }

            if (quantities.isEmpty()) {
                return Pair(listOf(), 0)
            }

            val highestQuantity = quantities.values.max()
            val topBuyers = customers.filter {
                quantities[it.cnpj] == highestQuantity
            }

            return Pair(topBuyers, highestQuantity)
        }

        fun ordersBetween(orders: List<Order>, start: Instant, end: Instant): List<Order> {
            return orders
                .filter {
                    val instant = DateUtils.toInstant(it.orderDate)
                    instant >= start && instant <= end
                }
                .sortedBy { it.orderDate }
        }

        fun monthlyRanking(orders: List<Order>): Map<String, List<Pair<String, Int>>> {
            val recentOrders = ordersSince(orders, DateUtils.monthsAgo(12))

            val quantitiesByMonth = mutableMapOf<String, MutableMap<String, Int>>()
            for (order in recentOrders) {
                val month = order.orderDate.substring(0, 7)
                val quantitiesByType = quantitiesByMonth.getOrPut(month) { mutableMapOf() }

                for (item in order.items) {
                    quantitiesByType[item.candyType] = (quantitiesByType[item.candyType] ?: 0) + item.quantity
                }
            }

            val ranking = mutableMapOf<String, List<Pair<String, Int>>>()
            for (entry in quantitiesByMonth.entries.sortedByDescending { it.key }) {
                ranking[entry.key] = entry.value.toList().sortedByDescending { it.second }
            }

            return ranking
        }

        fun averageTicketByType(orders: List<Order>): Map<String, Double> {
            val totals = mutableMapOf<String, Double>()
            val orderCounts = mutableMapOf<String, Int>()

            for (order in orders) {
                for (item in order.items) {
                    totals[item.candyType] = (totals[item.candyType] ?: 0.0) + item.quantity * item.unitPrice
                }

                for (candyType in order.items.map { it.candyType }.distinct()) {
                    orderCounts[candyType] = (orderCounts[candyType] ?: 0) + 1
                }
            }

            val averages = mutableMapOf<String, Double>()
            for ((candyType, total) in totals) {
                averages[candyType] = total / (orderCounts[candyType] ?: 1)
            }

            return averages
        }

        fun customersWithoutRecentPurchases(orders: List<Order>, customers: List<Customer>): List<Customer> {
            val buyers = ordersSince(orders, DateUtils.monthsAgo(3))
                .map { it.customerCnpj }
                .toSet()

            return customers.filter {
                it.cnpj !in buyers
            }
        }

        fun missingFields(customer: Customer): List<String> {
            val fields = mutableListOf<String>()

            if (customer.phone.isBlank()) {
                fields.add("Phone")
            }

            if (customer.address.isBlank()) {
                fields.add("Address")
            }

            if (customer.instagram.isBlank()) {
                fields.add("Instagram")
            }

            if (customer.whatsapp.isBlank()) {
                fields.add("WhatsApp")
            }

            return fields
        }

        fun incompleteCustomers(customers: List<Customer>): List<Customer> {
            return customers.filter {
                missingFields(it).isNotEmpty()
            }
        }
    }
}

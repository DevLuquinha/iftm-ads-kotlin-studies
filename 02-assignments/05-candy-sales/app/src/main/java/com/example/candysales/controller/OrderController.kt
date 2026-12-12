package com.example.candysales.controller

import android.util.Log
import com.example.candysales.model.firestore.FirestoreProperties
import com.example.candysales.model.firestore.Order
import com.example.candysales.utils.DateUtils
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class OrderController {
    private val database = Firebase.firestore

    fun validate(order: Order): Map<String, String> {
        val resultMap = mutableMapOf<String, String>()

        if (order.customerCnpj.isBlank()) {
            resultMap[FirestoreProperties.FIELD_CUSTOMER_CNPJ] = "Select a customer"
        }

        if (order.items.isEmpty()) {
            resultMap[FirestoreProperties.FIELD_ITEMS] = "Add at least one item"
        } else if (order.items.any { it.quantity <= 0 }) {
            resultMap[FirestoreProperties.FIELD_QUANTITY] =
                "The quantity of each item must be greater than zero"
        } else if (order.items.map { it.candyId }.distinct().size != order.items.size) {
            resultMap[FirestoreProperties.FIELD_ITEMS] = "The same product cannot be added twice"
        }

        return resultMap
    }

    fun insert(order: Order, onSuccess: (String) -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(order)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        checkCustomerExists(
            order.customerCnpj,
            onExists = {
                val orderId = generateOrderId()

                database.collection(FirestoreProperties.COLLECTION_ORDERS)
                    .whereEqualTo(FirestoreProperties.FIELD_ORDER_ID, orderId)
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        if (!querySnapshot.isEmpty) {
                            insert(order, onSuccess, onError)
                        } else {
                            val newOrder = order.copy(orderId = orderId, orderDate = DateUtils.now())

                            database.collection(FirestoreProperties.COLLECTION_ORDERS)
                                .document(orderId)
                                .set(newOrder)
                                .addOnSuccessListener {
                                    onSuccess(orderId)
                                }
                                .addOnFailureListener { error ->
                                    onError(error)
                                }
                        }
                    }
                    .addOnFailureListener { error ->
                        Log.e("TEST-DEV", "Something went wrong! Error: $error")
                        onError(error)
                    }
            },
            onError
        )
    }

    fun update(order: Order, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        if (order.orderId.isBlank()) {
            onError(Exception("The order code cannot be empty"))
            return
        }

        val resultMap = validate(order)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .document(order.orderId)
            .set(order)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    fun findAll(onSuccess: (List<Order>) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val orders = mutableListOf<Order>()
                for (document in querySnapshot) {
                    orders.add(document.toObject(Order::class.java))
                }

                onSuccess(orders)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun findByCustomer(
        customerCnpj: String,
        onSuccess: (List<Order>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .whereEqualTo(FirestoreProperties.FIELD_CUSTOMER_CNPJ, customerCnpj)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val orders = mutableListOf<Order>()
                for (document in querySnapshot) {
                    orders.add(document.toObject(Order::class.java))
                }

                onSuccess(orders)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun delete(orderId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .document(orderId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    private fun generateOrderId(): String {
        return (10000000..99999999).random().toString()
    }

    private fun checkCustomerExists(
        customerCnpj: String,
        onExists: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .whereEqualTo(FirestoreProperties.FIELD_CNPJ, customerCnpj)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    onError(Exception("The selected customer does not exist"))
                } else {
                    onExists()
                }
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }
}

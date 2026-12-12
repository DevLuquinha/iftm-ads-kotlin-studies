package com.example.candysales.controller

import android.util.Log
import com.example.candysales.model.Customer
import com.example.candysales.model.FirestoreProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class CustomerController {
    private val database = Firebase.firestore

    fun validate(customer: Customer): Map<String, String> {
        val resultMap = mutableMapOf<String, String>()

        if (customer.cnpj.isBlank()) {
            resultMap[FirestoreProperties.FIELD_CNPJ] = "The CNPJ cannot be empty"
        } else if (customer.cnpj.length != 14 || !customer.cnpj.all { it.isDigit() }) {
            resultMap[FirestoreProperties.FIELD_CNPJ] = "The CNPJ must have exactly 14 digits"
        } else if (!hasValidCheckDigits(customer.cnpj)) {
            resultMap[FirestoreProperties.FIELD_CNPJ] = "This CNPJ is not valid"
        }

        if (customer.name.isBlank()) {
            resultMap[FirestoreProperties.FIELD_NAME] = "The customer name cannot be empty"
        }

        if (customer.phone.isNotBlank() && !isValidPhone(customer.phone)) {
            resultMap[FirestoreProperties.FIELD_PHONE] =
                "The phone must have 10 or 11 digits (with the area code)"
        }

        if (customer.whatsapp.isNotBlank() && !isValidPhone(customer.whatsapp)) {
            resultMap[FirestoreProperties.FIELD_WHATSAPP] =
                "The WhatsApp must have 10 or 11 digits (with the area code)"
        }

        return resultMap
    }

    fun insert(customer: Customer, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(customer)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .whereEqualTo(FirestoreProperties.FIELD_CNPJ, customer.cnpj)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    onError(Exception("A customer with this CNPJ already exists"))
                } else {
                    database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
                        .document(customer.cnpj)
                        .set(customer)
                        .addOnSuccessListener {
                            onSuccess()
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
    }

    fun update(customer: Customer, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(customer)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .document(customer.cnpj)
            .set(customer)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    fun findAll(onSuccess: (List<Customer>) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val customers = mutableListOf<Customer>()
                for (document in querySnapshot) {
                    customers.add(document.toObject(Customer::class.java))
                }

                onSuccess(customers)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun findByCnpj(cnpj: String, onSuccess: (Customer?) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .whereEqualTo(FirestoreProperties.FIELD_CNPJ, cnpj)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    onSuccess(null)
                } else {
                    onSuccess(querySnapshot.documents.first().toObject(Customer::class.java))
                }
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun delete(cnpj: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .whereEqualTo(FirestoreProperties.FIELD_CUSTOMER_CNPJ, cnpj)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    deleteCustomerDocument(cnpj, onSuccess, onError)
                } else {
                    val total = querySnapshot.size()
                    var finished = 0
                    var failed = false
                    for (document in querySnapshot) {
                        document.reference.delete()
                            .addOnSuccessListener {
                                finished++

                                if (finished == total) {
                                    deleteCustomerDocument(cnpj, onSuccess, onError)
                                }
                            }
                            .addOnFailureListener {
                                if (!failed) {
                                    failed = true
                                    onError(it)
                                }
                            }
                    }
                }
            }
            .addOnFailureListener { exception ->
                onError(exception)
            }
    }

    private fun deleteCustomerDocument(cnpj: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CUSTOMERS)
            .document(cnpj)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.all { it.isDigit() } && phone.length in 10..11
    }

    private fun hasValidCheckDigits(cnpj: String): Boolean {
        val digits = cnpj.map { it.digitToInt() }
        if (digits.distinct().size == 1) {
            return false
        }

        val firstWeights = listOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        val secondWeights = listOf(6) + firstWeights

        val firstCheckDigit = calculateCheckDigit(digits.take(12), firstWeights)
        val secondCheckDigit = calculateCheckDigit(digits.take(13), secondWeights)

        return digits[12] == firstCheckDigit && digits[13] == secondCheckDigit
    }

    private fun calculateCheckDigit(digits: List<Int>, weights: List<Int>): Int {
        var sum = 0
        for (i in digits.indices) {
            sum += digits[i] * weights[i]
        }

        val remainder = sum % 11
        return if (remainder < 2) 0 else 11 - remainder
    }
}

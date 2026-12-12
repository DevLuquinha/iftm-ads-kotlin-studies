package com.example.candysales.controller

import android.util.Log
import com.example.candysales.model.firestore.FirestoreProperties
import com.example.candysales.model.firestore.Order
import com.example.candysales.model.firestore.Product
import com.example.candysales.model.types.CandyTypes
import com.example.candysales.model.types.FlavorStrengths
import com.example.candysales.model.types.PackagingTypes
import com.example.candysales.model.types.Textures
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class ProductController {
    private val database = Firebase.firestore

    fun validate(product: Product): Map<String, String> {
        val resultMap = mutableMapOf<String, String>()

        if (product.candyId.isBlank()) {
            resultMap[FirestoreProperties.FIELD_CANDY_ID] = "The candy ID cannot be empty"
        } else if (product.candyId.contains("/")) {
            resultMap[FirestoreProperties.FIELD_CANDY_ID] = "The candy ID cannot contain \"/\""
        }

        if (product.candyType !in CandyTypes.ALL) {
            resultMap[FirestoreProperties.FIELD_CANDY_TYPE] = "Select a candy type"
        }

        if (product.flavorStrength !in FlavorStrengths.ALL) {
            resultMap[FirestoreProperties.FIELD_FLAVOR_STRENGTH] = "Select a flavor strength"
        }

        if (product.texture !in Textures.ALL) {
            resultMap[FirestoreProperties.FIELD_TEXTURE] = "Select a texture"
        } else if (product.candyType == CandyTypes.RAPADURA && product.texture != Textures.BAR) {
            resultMap[FirestoreProperties.FIELD_TEXTURE] = "Rapadura is always sold as a bar"
        }

        if (product.packagingType !in PackagingTypes.ALL) {
            resultMap[FirestoreProperties.FIELD_PACKAGING_TYPE] = "Select a packaging type"
        }

        if (product.price <= 0) {
            resultMap[FirestoreProperties.FIELD_PRICE] = "The price must be greater than zero"
        }

        return resultMap
    }

    fun insert(product: Product, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(product)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
            .whereEqualTo(FirestoreProperties.FIELD_CANDY_ID, product.candyId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (!querySnapshot.isEmpty) {
                    onError(Exception("A product with this candy ID already exists"))
                } else {
                    database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
                        .document(product.candyId)
                        .set(product)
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

    fun update(product: Product, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(product)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
            .document(product.candyId)
            .set(product)
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    fun findAll(onSuccess: (List<Product>) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val products = mutableListOf<Product>()
                for (document in querySnapshot) {
                    products.add(document.toObject(Product::class.java))
                }

                onSuccess(products)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun findByCandyId(candyId: String, onSuccess: (Product?) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
            .whereEqualTo(FirestoreProperties.FIELD_CANDY_ID, candyId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    onSuccess(null)
                } else {
                    onSuccess(querySnapshot.documents.first().toObject(Product::class.java))
                }
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun delete(candyId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_ORDERS)
            .get()
            .addOnSuccessListener { querySnapshot ->
                var usedInOrder = false
                for (document in querySnapshot) {
                    val order = document.toObject(Order::class.java)
                    if (order.items.any { it.candyId == candyId }) {
                        usedInOrder = true
                    }
                }

                if (usedInOrder) {
                    onError(Exception("This product is in an order and cannot be deleted"))
                } else {
                    database.collection(FirestoreProperties.COLLECTION_PRODUCTS)
                        .document(candyId)
                        .delete()
                        .addOnSuccessListener {
                            onSuccess()
                        }
                        .addOnFailureListener { error ->
                            onError(error)
                        }
                }
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }
}

package com.example.cheesebreadproduction.controller

import android.util.Log
import com.example.cheesebreadproduction.model.Branch
import com.example.cheesebreadproduction.model.CheeseBread
import com.example.cheesebreadproduction.model.CheeseBreadTypes
import com.example.cheesebreadproduction.model.FirestoreProperties
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

class CheeseBreadController {
    private val database = Firebase.firestore

    fun validate(cheeseBread: CheeseBread): Map<String, String> {
        val resultMap = mutableMapOf<String, String>()

        if (cheeseBread.cheeseBreadId.isBlank()) {
            resultMap[FirestoreProperties.FIELD_CHEESE_BREAD_ID] =
                "The cheese bread ID cannot be empty"
        } else if (cheeseBread.cheeseBreadId.contains("/")) {
            resultMap[FirestoreProperties.FIELD_CHEESE_BREAD_ID] =
                "The cheese bread ID cannot contain \"/\""
        }

        if (cheeseBread.name.isBlank()) {
            resultMap[FirestoreProperties.FIELD_NAME] = "The cheese bread name cannot be empty"
        }

        if (cheeseBread.type !in CheeseBreadTypes.ALL) {
            resultMap[FirestoreProperties.FIELD_TYPE] =
                "The cheese bread type is limited to ${CheeseBreadTypes.ALL.joinToString()}"
        }

        if (cheeseBread.aroma !in 1..5) {
            resultMap[FirestoreProperties.FIELD_AROMA] =
                "The aroma note is limited to 1, 2, 3, 4 or 5"
        }

        if (cheeseBread.appearance !in 1..5) {
            resultMap[FirestoreProperties.FIELD_APPEARANCE] =
                "The appearance note is limited to 1, 2, 3, 4 or 5"
        }

        if (cheeseBread.regularShape !in 1..5) {
            resultMap[FirestoreProperties.FIELD_REGULAR_SHAPE] =
                "The regularShape note is limited to 1, 2, 3, 4 or 5"
        }

        if (cheeseBread.flavor !in 1..5) {
            resultMap[FirestoreProperties.FIELD_FLAVOR] =
                "The flavor note is limited to 1, 2, 3, 4 or 5"
        }

        if (cheeseBread.price <= 0) {
            resultMap[FirestoreProperties.FIELD_PRICE] =
                "The price must be greater than zero"
        }

        if (cheeseBread.branchId.isBlank()) {
            resultMap[FirestoreProperties.FIELD_BRANCH_ID] = "The branch ID cannot be empty"
        }

        return resultMap
    }

    fun insert(cheeseBread: CheeseBread, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(cheeseBread)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        checkBranchExists(
            cheeseBread.branchId,
            onExists = {
                database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
                    .whereEqualTo(
                        FirestoreProperties.FIELD_CHEESE_BREAD_ID,
                        cheeseBread.cheeseBreadId
                    )
                    .get()
                    .addOnSuccessListener { querySnapshot ->
                        if (!querySnapshot.isEmpty) {
                            onError(Exception("A cheese bread with this ID already exists"))
                        } else {
                            database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
                                .document(cheeseBread.cheeseBreadId)
                                .set(cheeseBread)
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
            },
            onError
        )
    }

    fun update(cheeseBread: CheeseBread, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val resultMap = validate(cheeseBread)
        if (resultMap.isNotEmpty()) {
            onError(Exception(resultMap.values.first()))
            return
        }

        checkBranchExists(
            cheeseBread.branchId,
            onExists = {
                database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
                    .document(cheeseBread.cheeseBreadId)
                    .set(cheeseBread)
                    .addOnSuccessListener {
                        onSuccess()
                    }
                    .addOnFailureListener { error ->
                        onError(error)
                    }
            },
            onError
        )
    }

    fun findAll(onSuccess: (List<CheeseBread>) -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val cheeseBreads = mutableListOf<CheeseBread>()
                for (document in querySnapshot) {
                    cheeseBreads.add(document.toObject(CheeseBread::class.java))
                }

                onSuccess(cheeseBreads)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun findByBranch(
        branchId: String,
        onSuccess: (List<CheeseBread>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
            .whereEqualTo(FirestoreProperties.FIELD_BRANCH_ID, branchId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                val cheeseBreads = mutableListOf<CheeseBread>()
                for (document in querySnapshot) {
                    cheeseBreads.add(document.toObject(CheeseBread::class.java))
                }

                onSuccess(cheeseBreads)
            }
            .addOnFailureListener {
                onError(it)
            }
    }

    fun delete(cheeseBreadId: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        database.collection(FirestoreProperties.COLLECTION_CHEESE_BREADS)
            .document(cheeseBreadId)
            .delete()
            .addOnSuccessListener {
                onSuccess()
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }

    private fun checkBranchExists(
        branchId: String,
        onExists: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        database.collection(FirestoreProperties.COLLECTION_BRANCHES)
            .whereEqualTo(FirestoreProperties.FIELD_BRANCH_ID, branchId)
            .get()
            .addOnSuccessListener { querySnapshot ->
                if (querySnapshot.isEmpty) {
                    onError(Exception("The selected branch does not exist"))
                } else {
                    onExists()
                }
            }
            .addOnFailureListener { error ->
                onError(error)
            }
    }
}